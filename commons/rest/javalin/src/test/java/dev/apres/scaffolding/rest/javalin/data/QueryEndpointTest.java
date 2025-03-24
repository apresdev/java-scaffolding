package dev.apres.scaffolding.rest.javalin.data;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;

import com.google.common.truth.Truth;
import io.javalin.Javalin;
import io.javalin.testtools.HttpClient;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlDbConnectorFactory;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.SqlRecord;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.db.sql.SqlRecordReader;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint.Type;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.util.Resources;

class QueryEndpointTest extends TestRest {

  @Mock
  private SqlDbConnectorFactory factory;
  @Mock
  private SqlDbConnector connector;
  @Mock
  private AppConfig config;
  @Mock
  private DbConfig dbConfig;
  @Mock
  private SqlRecordReader reader;
  @Captor
  private ArgumentCaptor<SqlRecordBuilder<List<Object>>> sqlRecordBuilder;

  private QueryEndpoint endpoint;
  private SqlRecordBuilder<MyData> recordBuilder;
  private Javalin app;

  @BeforeEach
  void beforeEach() throws Exception {
    endpoint = new TestEndpoint();
    when(config.get("test")).thenReturn(dbConfig);
    when(config.get("table")).thenReturn("table");
    when(factory.connector(dbConfig)).thenReturn(connector);
    endpoint.configure(yaml(), factory, config, new PatternReplacementResolver(PatternReplacementResolver.VARIABLE_PATTERN, config::get));

    recordBuilder = _MyData_SqlRecordBuilder::buildByName;
    app = createJavalinApp();
  }

  @ParameterizedTest
  @MethodSource("parameters")
  void testExecuteList(String operation, Integer limit, Function<HttpClient, Response> call) throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(new SqlQuery("""
                                     SELECT col1, col2
                                     FROM table
                                     WHERE col3 = ?
                                     LIMIT ?\
                                     """, SqlParameter.object("val"), SqlParameter.object(String.valueOf(limit))), recordBuilder))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery("""
                                      /* count */ SELECT count(*)
                                      FROM table
                                      WHERE col3 = ?
                                      """, SqlParameter.object("val"))))
        .thenReturn(12L);

    app.post("/test", ctx -> endpoint.execute(ctx, operation, Type.LIST, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = call.apply(client);
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c"}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteGet() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    when(connector.get(new SqlQuery("""
                                    SELECT col1, col2
                                    FROM table
                                    WHERE id = ?
                                    """, SqlParameter.object("id1")), recordBuilder))
        .thenReturn(record1);

    app.get("/test/{id}", ctx -> endpoint.execute(ctx, "testGet", Type.GET, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test/id1");
      assertResponse(response, 200,
                     """
                     {"status":"success","data":{"col1":"a","col2":"b"}}\
                     """
      );
    });
  }

  @Test
  void testExecuteListMissingParameter() throws Exception {
    app.get("/test", ctx -> endpoint.execute(ctx, "testList", Type.LIST, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test");
      assertResponse(response, 400, """
                                    {"status":"failure",\
                                    "data":[{"message":"missing_parameter","description":"Missing replacement value for 'req.query.param'"}]}\
                                    """);
    });
    verifyNoInteractions(connector);
  }

  @Test
  void testExecuteListIn() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(
        new SqlQuery(
            """
            SELECT col1, col2
            FROM table
            WHERE col3 IN (?, ?, ?)
              AND usr = ?
            """,
            SqlParameter.object("val1"),
            SqlParameter.object("val2"),
            SqlParameter.object("val3"),
            SqlParameter.object("usr1")
        ),
        recordBuilder
    ))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery(
        """
        /* count */ SELECT count(*)
        FROM table
        WHERE col3 IN (?, ?, ?)
          AND usr = ?
        """,
        SqlParameter.object("val1"),
        SqlParameter.object("val2"),
        SqlParameter.object("val3"),
        SqlParameter.object("usr1")
    )))
        .thenReturn(12L);

    app.get("/auth/test", ctx -> endpoint.execute(ctx, "testListIn", Type.LIST, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/auth/test?param=val1&param=val2&param=val3", auth("usr1"));
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c"}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteListInSingleValue() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(
        new SqlQuery(
            """
            SELECT col1, col2
            FROM table
            WHERE col3 IN (?)
              AND usr = ?
            """,
            SqlParameter.object("val1"),
            SqlParameter.object("usr1")
        ),
        recordBuilder
    ))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery(
        """
        /* count */ SELECT count(*)
        FROM table
        WHERE col3 IN (?)
          AND usr = ?
        """,
        SqlParameter.object("val1"),
        SqlParameter.object("usr1")
    )))
        .thenReturn(12L);

    app.get("/auth/test", ctx -> endpoint.execute(ctx, "testListIn", Type.LIST, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/auth/test?param=val1", auth("usr1"));
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c"}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteListInEmpty() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(
        new SqlQuery(
            """
            SELECT col1, col2
            FROM table
            WHERE col3 IN (NULL)
              AND usr = ?
            """,
            SqlParameter.object("usr1")
        ),
        recordBuilder
    ))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery(
        """
        /* count */ SELECT count(*)
        FROM table
        WHERE col3 IN (NULL)
          AND usr = ?
        """,
        SqlParameter.object("usr1")
    )))
        .thenReturn(12L);

    app.get("/auth/test", ctx -> endpoint.execute(ctx, "testListIn", Type.LIST, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/auth/test", auth("usr1"));
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c"}]}\
                     """
      );
    });
  }

  @Test
  @SuppressWarnings("unchecked")
  void testExecuteException() throws Exception {
    when(connector.get(any(SqlQuery.class), any(SqlRecordBuilder.class)))
        .thenThrow(new DbException("db error"));

    app.get("/test/{id}", ctx -> endpoint.execute(ctx, "testGet", Type.GET, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test/id1");
      assertResponse(response, 500,
                     """
                     {"status":"failure","data":[{"message":"db_error","description":"Error fetching data from the database"}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteListCustomCount() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(new SqlQuery("""
                                     SELECT col1, col2
                                     FROM table
                                     WHERE col3 = ?
                                     LIMIT ?
                                     """, SqlParameter.object("val"), SqlParameter.object("10")), recordBuilder))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery("""
                                      SELECT count(*)
                                      FROM table
                                      WHERE col3 = ?
                                      """, SqlParameter.object("val"))))
        .thenReturn(12L);

    app.get("/test", ctx -> endpoint.execute(ctx, "testListCustomCount", Type.LIST, recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test?param=val&limit=10");
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c"}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteReport() throws Exception {
    List<Object> record1 = List.of("v1", 1);
    List<Object> record2 = List.of("v2", 2);
    when(connector.list(
        eq(new SqlQuery("""
                        SELECT col1, col2
                        FROM table
                        WHERE col3 = ?
                        LIMIT ?\
                        """, SqlParameter.object("val"), SqlParameter.object(String.valueOf(10)))),
        sqlRecordBuilder.capture()
    )).thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery("""
                                      /* count */ SELECT count(*)
                                      FROM table
                                      WHERE col3 = ?
                                      """, SqlParameter.object("val"))))
        .thenReturn(12L);

    app.post("/reports/{reportId}", ctx -> endpoint.report(ctx, "reportId"));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post("/reports/report1?param=val&limit=10");
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"columns":[\
                     {"name":"col1","columnType":"dimension","dataType":{"type":"string"},"sortable":true},\
                     {"name":"col2","columnType":"measure","dataType":{"type":"number"},"sortable":true}],"total":12}\
                     ,"data":[["v1",1],["v2",2]]}\
                     """
      );
    });

    Truth.assertThat(sqlRecordBuilder.getAllValues()).hasSize(1);
    when(reader.read(1, SimpleType.STRING)).thenReturn("v1");
    when(reader.read(2, SimpleType.NUMBER)).thenReturn(1);
    Collection<Object> record = sqlRecordBuilder.getValue().build(reader);
    Truth.assertThat(record).containsExactly("v1", 1).inOrder();
  }

  @Test
  void testExecuteMissingReport() throws Exception {
    app.post("/reports/{reportId}", ctx -> endpoint.report(ctx, "reportId"));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post("/reports/report2");
      assertResponse(response, 404,
                     """
                     {"status":"failure","data":[{"message":"missing_report","description":"Unknown report ID report2"}]}\
                     """
      );
    });
  }

  @Test
  @SuppressWarnings("unchecked")
  void testExecuteReportDbException() throws Exception {
    when(connector.list(any(SqlQuery.class), any(SqlRecordBuilder.class)))
        .thenThrow(new DbException("db error"));

    app.post("/reports/{reportId}", ctx -> endpoint.report(ctx, "reportId"));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.post("/reports/report1?param=val&limit=10");
      assertResponse(response, 500,
                     """
                     {"status":"failure","data":[{"message":"db_error","description":"Error fetching data from the database"}]}\
                     """
      );
    });
  }

  private static Stream<Arguments> parameters() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(
            "testList",
            100,
            (Function<HttpClient, Response>) client -> client.post("/test?param=val&limit=100")
        ))
        .add(Arguments.of(
            "testListHeaderParam",
            10,
            (Function<HttpClient, Response>) client -> client.post("/test?limit=10", null, req -> req.header("param", "val"))
        ))
        .add(Arguments.of(
            "testListCookieParam",
            10,
            (Function<HttpClient, Response>) client -> client.post("/test?limit=10", null, req -> req.header("Cookie", "param=val"))
        ))
        .add(Arguments.of(
            "testListBodyParam",
            10,
            (Function<HttpClient, Response>) client -> client.post("/test?limit=10", Map.of("param", "val"))
        ))
        .build();
  }

  @Model
  @SqlRecord
      /* default */ interface MyData {

    @Nullable
    String col1();

    @Nullable
    String col2();

  }

  private static class TestEndpoint extends QueryEndpoint {

    @Override
    protected InputStreamSupplier queries() {
      return IoSuppliers.from(Resources.find("test-operations.yaml").get());
    }

  }

}
