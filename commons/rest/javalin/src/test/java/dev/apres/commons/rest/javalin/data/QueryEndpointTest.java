package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;

import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.testtools.HttpClient;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlDbConnectorFactory;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.SqlRecord;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.rest.javalin.data.EndpointParameter.ParameterType;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint.Type;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.serde.jackson.yaml.DaggerYamlSerdeTest_YamlComponent;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.util.Resources;

class QueryEndpointTest extends BaseTest implements TestRest, TestWithJacksonPolymorphism {

  @Mock
  private SqlDbConnectorFactory factory;
  @Mock
  private SqlDbConnector connector;
  @Mock
  private AppConfig config;
  @Mock
  private DbConfig dbConfig;

  private QueryEndpoint endpoint;
  private SqlRecordBuilder<MyData> recordBuilder;
  private Javalin app;

  @BeforeEach
  void beforeEach() throws Exception {
    endpoint = new TestEndpoint();
    when(config.get("test")).thenReturn(dbConfig);
    when(factory.connector(dbConfig)).thenReturn(connector);
    endpoint.configure(DaggerYamlSerdeTest_YamlComponent.create().yamlSerde(), factory, config);

    recordBuilder = _MyData_SqlRecordBuilder::buildByName;
    app = Javalin.create();
  }

  @ParameterizedTest
  @MethodSource("parameters")
  void testExecuteList(EndpointParameter parameter, Function<HttpClient, Response> call) throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(new SqlQuery("""
                                     SELECT
                                       col1, col2
                                     FROM table
                                     WHERE col3 = ?

                                     """, SqlParameter.object("val")), recordBuilder))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery("""
                                      SELECT count(*)
                                      FROM table
                                      WHERE col3 = ?

                                      """, SqlParameter.object("val"))))
        .thenReturn(12L);

    app.get("/test", ctx -> endpoint.execute(ctx, "testList", Type.LIST, List.of(parameter), recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = call.apply(client);
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c","col2":null}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteGet() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    when(connector.get(new SqlQuery("""
                                    SELECT
                                      col1, col2
                                    FROM table
                                    WHERE id = ?

                                    """, SqlParameter.object("id1")), recordBuilder))
        .thenReturn(record1);

    EndpointParameter parameter = new EndpointParameter(ParameterType.PATH, "id", SimpleType.STRING, true);
    app.get("/test/{id}", ctx -> endpoint.execute(ctx, "testGet", Type.GET, List.of(parameter), recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test/id1");
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":null,"data":{"col1":"a","col2":"b"}}\
                     """
      );
    });
  }

  @Test
  void testExecuteListMissingParameter() throws Exception {
    EndpointParameter parameter = new EndpointParameter(ParameterType.QUERY, "param", SimpleType.STRING, true);
    app.get("/test", ctx -> endpoint.execute(ctx, "testList", Type.LIST, List.of(parameter), recordBuilder));
    app.exception(InvalidArgumentException.class, (exception, ctx) -> {
      ctx.status(HttpStatus.BAD_REQUEST);
      ctx.json(exception.getMessage());
    });
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test");
      assertResponse(response, 400, "Missing required parameter 'param' in QUERY");
    });
    verifyNoInteractions(connector);
  }

  @Test
  void testExecuteListIn() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(
        new SqlQuery("""
                     SELECT
                       col1, col2
                     FROM table
                     WHERE col3 IN (?, ?, ?)

                     """, SqlParameter.object("val1"), SqlParameter.object("val2"), SqlParameter.object("val3")),
        recordBuilder
    ))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery("""
                                      SELECT count(*)
                                      FROM table
                                      WHERE col3 IN (?, ?, ?)

                                      """, SqlParameter.object("val1"), SqlParameter.object("val2"), SqlParameter.object("val3"))))
        .thenReturn(12L);

    EndpointParameter parameter = new EndpointParameter(ParameterType.QUERY, "param", new ArrayType(SimpleType.STRING), true);
    app.get("/test", ctx -> endpoint.execute(ctx, "testListIn", Type.LIST, List.of(parameter), recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test?param=val1&param=val2&param=val3");
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c","col2":null}]}\
                     """
      );
    });
  }

  @Test
  void testExecuteListInSingleValue() throws Exception {
    MyData record1 = _MyData.builder().col1("a").col2("b").build();
    MyData record2 = _MyData.builder().col1("c").build();
    when(connector.list(
        new SqlQuery("""
                     SELECT
                       col1, col2
                     FROM table
                     WHERE col3 IN (?)

                     """, SqlParameter.object("val1")),
        recordBuilder
    ))
        .thenReturn(List.of(record1, record2));
    when(connector.count(new SqlQuery("""
                                      SELECT count(*)
                                      FROM table
                                      WHERE col3 IN (?)

                                      """, SqlParameter.object("val1"))))
        .thenReturn(12L);

    EndpointParameter parameter = new EndpointParameter(ParameterType.QUERY, "param", new ArrayType(SimpleType.STRING), true);
    app.get("/test", ctx -> endpoint.execute(ctx, "testListIn", Type.LIST, List.of(parameter), recordBuilder));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/test?param=val1");
      assertResponse(response, 200,
                     """
                     {"status":"success","metadata":{"total":12},"data":[{"col1":"a","col2":"b"},{"col1":"c","col2":null}]}\
                     """
      );
    });
  }

  private static Stream<Arguments> parameters() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(
            new EndpointParameter(ParameterType.QUERY, "param", SimpleType.STRING, true),
            (Function<HttpClient, Response>) client -> client.get("/test?param=val")
        ))
        .add(Arguments.of(
            new EndpointParameter(ParameterType.HEADER, "param", SimpleType.STRING, true),
            (Function<HttpClient, Response>) client -> client.get("/test", req -> req.header("param", "val"))
        ))
        .add(Arguments.of(
            new EndpointParameter(ParameterType.COOKIE, "param", SimpleType.STRING, true),
            (Function<HttpClient, Response>) client -> client.get("/test", req -> req.header("Cookie", "param=val"))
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
