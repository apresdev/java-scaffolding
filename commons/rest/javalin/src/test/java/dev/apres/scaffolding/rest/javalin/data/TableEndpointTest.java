package dev.apres.scaffolding.rest.javalin.data;

import static dev.apres.scaffolding.monitoring.MonitoringManagerSubject.monitoringManagers;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.testtools.HttpClient;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.InvalidItemException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.table.TableDbConfig;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TableDbConnectorFactory;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table._TableListResponse;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.validation.ValidationError;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.monitoring.TimerSubject;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.test.TestHelper;

class TableEndpointTest extends TestRest {

  private static final UUID ID = UUID.fromString("05504b33-3be2-4fe8-a463-342575d8bb12");
  private static final ZonedDateTime CREATED_AT = ZonedDateTime.parse("2024-06-30T01:00:04.027631776Z");
  private static final ZonedDateTime UPDATED_AT = ZonedDateTime.parse("2024-06-30T02:00:04.027631776Z");

  SimpleMeterRegistry meterRegistry;
  @Mock
  MonitoringManager monitoringManager;
  @Mock
  TableDbConnector connector;
  @Mock
  TableDbConnectorFactory tableDbConnectorFactory;
  @Mock
  AppConfig appConfig;
  @Mock
  TableDbConfig tableDbConfig;
  private Javalin app;
  private TableEndpoint endpoint;

  @BeforeEach
  void setUp() {
    meterRegistry = new SimpleMeterRegistry();
    doReturn(meterRegistry).when(monitoringManager).registry();

    when(connector.list(any(), any(), any(), any())).thenReturn(
        _TableListResponse.builder()
            .count(3)
            .data(Stream.of("1", "2", "3"))
            .build()
    );

    when(connector.query(any(), any(), any(), any(), any())).thenReturn(
        _TableListResponse.builder()
            .count(2)
            .data(Stream.of("1", "3"))
            .build()
    );

    doAnswer(
        invocationOnMock ->
            _Widget.builder()
                .id(ID)
                .name(invocationOnMock.getArgument(3, WidgetInput.class).name())
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .build()
    )
        .when(connector).create(any(), any(), any(), any(), any());

    doAnswer(
        invocationOnMock ->
            _Widget.builder()
                .id(UUID.fromString(invocationOnMock.getArgument(1, String.class)))
                .name("testRetrieve")
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .build()
    )
        .when(connector).retrieve(any(), anyString(), any(TableKey.class));

    doAnswer(
        invocationOnMock ->
            _Widget.builder()
                .id(UUID.fromString(invocationOnMock.getArgument(1, String.class)))
                .name(invocationOnMock.getArgument(4, WidgetInput.class).name())
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build()
    )
        .when(connector).update(any(), anyString(), any(), any(), any());

    doAnswer(
        invocationOnMock ->
            _Widget.builder()
                .id(UUID.fromString(invocationOnMock.getArgument(1, String.class)))
                .name(invocationOnMock.getArgument(4, WidgetInput.class).name())
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build()
    )
        .when(connector).upsert(any(), anyString(), any(), any(), any());

    when(appConfig.get(anyString())).thenReturn(tableDbConfig);
    when(tableDbConnectorFactory.connector(any())).thenReturn(connector);

    endpoint = new TableEndpoint("test");
    endpoint.configure(
        tableDbConnectorFactory,
        appConfig,
        monitoringManager
    );

    app = createJavalinApp();
    app.get(
        "/widgets",
        ctx -> endpoint.list(
            ctx, Widget.class, TableKey.parse("tenant:123"), null, null
        )
    );
    app.post(
        "/search/widgets",
        ctx -> endpoint.query(
            ctx,
            Widget.class,
            TableKey.parse("tenant:123"),
            Expressions.eq(Expressions.attribute("name"), Expressions.constant("test")),
            null,
            null
        )
    );
    app.post(
        "/widgets", ctx -> endpoint.create(
            ctx,
            Widget.class,
            TableKey.parse("tenant:123"),
            WidgetInput.class,
            ctx.bodyAsClass(WidgetInput.class),
            TableDbConnector::defaultIdentifier
        ));
    app.get(
        "/widgets/{widgetId}",
        ctx -> endpoint.retrieve(
            ctx, Widget.class, ctx.pathParam("widgetId"), TableKey.parse("tenant:123")
        )
    );
    app.put(
        "/widgets/{widgetId}",
        ctx -> endpoint.update(
            ctx, Widget.class, ctx.pathParam("widgetId"), TableKey.parse("tenant:123"), WidgetInput.class, ctx.bodyAsClass(WidgetInput.class)
        )
    );
    app.delete(
        "/widgets/{widgetId}",
        ctx -> endpoint.delete(
            ctx, Widget.class, ctx.pathParam("widgetId"), TableKey.parse("tenant:123")
        )
    );
    app.put(
        "/upsert/widgets/{widgetId}",
        ctx -> endpoint.upsert(
            ctx, Widget.class, ctx.pathParam("widgetId"), TableKey.parse("tenant:123"), WidgetInput.class, ctx.bodyAsClass(WidgetInput.class)
        )
    );
  }

  @Test
  void testList() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = list().apply(client);
      assertResponse(
          response,
          HttpStatus.OK.getCode(),
          """
          {"status":"success","metadata":{"total":3},"data":["1","2","3"]}\
          """
      );

      verify(connector, times(1)).list(any(), any(), any(), any());
      assertSuccessMetrics("list");
    });

  }

  @Test
  void testQuery() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = query().apply(client);
      assertResponse(
          response,
          HttpStatus.OK.getCode(),
          """
          {"status":"success","metadata":{"total":2},"data":["1","3"]}\
          """
      );

      verify(connector, times(1)).query(any(), any(), any(), any(), any());
      assertSuccessMetrics("query");
    });

  }

  @Test
  void testCreate() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = create().apply(client);
      assertResponse(
          response,
          HttpStatus.CREATED.getCode(),
          """
          {"status":"success","data":{"name":"testCreate","createdAt":"2024-06-30T01:00:04.027631776Z","updatedAt":"2024-06-30T01:00:04.027631776Z",\
          "id":"05504b33-3be2-4fe8-a463-342575d8bb12"}}\
          """
      );

      verify(connector, times(1)).create(any(), any(), any(), any(), any());
      assertSuccessMetrics("create");
    });
  }

  @Test
  void testRetrieve() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = retrieve().apply(client);
      assertResponse(
          response,
          HttpStatus.OK.getCode(),
          """
          {"status":"success","data":{"name":"testRetrieve","createdAt":"2024-06-30T01:00:04.027631776Z","updatedAt":"2024-06-30T01:00:04.027631776Z"\
          ,"id":"05504b33-3be2-4fe8-a463-342575d8bb12"}}\
          """
      );

      verify(connector, times(1)).retrieve(any(), any(), any());
      assertSuccessMetrics("retrieve");
    });
  }

  @Test
  void testUpdate() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = update().apply(client);
      assertResponse(
          response,
          HttpStatus.OK.getCode(),
          """
          {"status":"success","data":{"name":"testUpdate","createdAt":"2024-06-30T01:00:04.027631776Z","updatedAt":"2024-06-30T02:00:04.027631776Z",\
          "id":"05504b33-3be2-4fe8-a463-342575d8bb12"}}\
          """
      );

      verify(connector, times(1)).update(any(), any(), any(), any(), any());
      assertSuccessMetrics("update");
    });
  }

  @Test
  void testDelete() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = delete().apply(client);
      assertResponse(
          response,
          HttpStatus.NO_CONTENT.getCode(),
          ""
      );

      verify(connector, times(1)).delete(any(), any(), any());
      assertSuccessMetrics("delete");
    });
  }

  @Test
  void testUpsert() {
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = upsert().apply(client);
      assertResponse(
          response,
          HttpStatus.OK.getCode(),
          """
          {"status":"success","data":{"name":"testUpsert","createdAt":"2024-06-30T01:00:04.027631776Z","updatedAt":"2024-06-30T02:00:04.027631776Z",\
          "id":"05504b33-3be2-4fe8-a463-342575d8bb12"}}\
          """
      );

      verify(connector, times(1)).upsert(any(), any(), any(), any(), any());
      assertSuccessMetrics("upsert");
    });
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("badRequest")
  void testBadRequest(@Nonnull final String operation, @Nonnull final Function<HttpClient, Response> testCase) {

    final var errors = List.of(ValidationError.from("not recognized", "name"));
    doThrow(new InvalidItemException(WidgetInput.class, errors)).when(connector).create(any(), any(), any(), any(), any());
    doThrow(new InvalidItemException(WidgetInput.class, errors)).when(connector).update(any(), any(), any(), any(), any());
    doThrow(new InvalidItemException(WidgetInput.class, errors)).when(connector).upsert(any(), any(), any(), any(), any());

    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = testCase.apply(client);
      assertResponse(
          response,
          HttpStatus.BAD_REQUEST.getCode(),
          """
          {"status":"failure","data":[{"message":"not recognized","path":"name"}]}\
          """
      );

      assertFailureMetrics(operation);
    });
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("notFound")
  void testNotFound(@Nonnull final String operation, @Nonnull final Function<HttpClient, Response> testCase) {

    doThrow(new ItemNotFoundException("item already exists")).when(connector).retrieve(any(), any(), any());
    doThrow(new ItemNotFoundException("item already exists")).when(connector).update(any(), any(), any(), any(), any());
    doThrow(new ItemNotFoundException("item already exists")).when(connector).delete(any(), any(), any());
    doThrow(new ItemNotFoundException("item already exists")).when(connector).upsert(any(), any(), any(), any(), any());

    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = testCase.apply(client);
      assertResponse(
          response,
          HttpStatus.NOT_FOUND.getCode(),
          """
          {"status":"failure","data":[{"message":"not_found","description":"no item exists with id 05504b33-3be2-4fe8-a463-342575d8bb12"}]}\
          """
      );

      assertFailureMetrics(operation);
    });
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("forbidden")
  void testAccessDenied(@Nonnull final String operation, @Nonnull final Function<HttpClient, Response> testCase) {

    doThrow(new AccessForbiddenException("forbidden")).when(connector).list(any(), any(), any(), any());
    doThrow(new AccessForbiddenException("forbidden")).when(connector).query(any(), any(), any(), any(), any());
    doThrow(new AccessForbiddenException("forbidden")).when(connector).create(any(), any(), any(), any(), any());
    doThrow(new AccessForbiddenException("forbidden")).when(connector).retrieve(any(), any(), any());
    doThrow(new AccessForbiddenException("forbidden")).when(connector).update(any(), any(), any(), any(), any());
    doThrow(new AccessForbiddenException("forbidden")).when(connector).delete(any(), any(), any());
    doThrow(new AccessForbiddenException("forbidden")).when(connector).upsert(any(), any(), any(), any(), any());

    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = testCase.apply(client);
      assertResponse(
          response,
          HttpStatus.FORBIDDEN.getCode(),
          """
          {"status":"failure","data":[{"message":"forbidden","description":"could not complete request, insufficient privileges"}]}\
          """
      );

      assertFailureMetrics(operation);
    });
  }

  @Test
  void testCreateConflict() {

    doThrow(new ItemAlreadyExistsException("item already exists")).when(connector).create(any(), any(), any(), any(), any());

    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = create().apply(client);
      assertResponse(
          response,
          HttpStatus.CONFLICT.getCode(),
          """
          {"status":"failure","data":[{"message":"conflict","description":"could not complete request, an item with the same id already exists"}]}\
          """
      );

      assertFailureMetrics("create");
    });
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("internalServerErrors")
  void testInternalServerError(
      @Nonnull final String operation,
      @Nonnull final Function<HttpClient, Response> testCase,
      @Nonnull final String expectedError
  ) {

    doThrow(new DbException("random error")).when(connector).list(any(), any(), any(), any());
    doThrow(new DbException("random error")).when(connector).query(any(), any(), any(), any(), any());
    doThrow(new DbException("random error")).when(connector).create(any(), any(), any(), any(), any());
    doThrow(new DbException("random error")).when(connector).retrieve(any(), any(), any());
    doThrow(new DbException("random error")).when(connector).update(any(), any(), any(), any(), any());
    doThrow(new DbException("random error")).when(connector).delete(any(), any(), any());
    doThrow(new DbException("random error")).when(connector).upsert(any(), any(), any(), any(), any());

    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      final var response = testCase.apply(client);
      assertResponse(
          response,
          HttpStatus.INTERNAL_SERVER_ERROR.getCode(),
          Messages.format(
              """
              {"status":"failure","data":[{"message":"db_error","description":"{}"}]}\
              """,
              expectedError
          )
      );

      assertFailureMetrics(operation);
    });
  }

  private void assertSuccessMetrics(@Nonnull final String operation) {
    assertMetrics(operation, 0);
  }

  private void assertFailureMetrics(@Nonnull final String operation) {
    assertMetrics(operation, 1);
  }

  private void assertMetrics(@Nonnull final String operation, final double failureCount) {
    TestHelper.assertAll(
        Truth.assertAbout(monitoringManagers())
            .that(monitoringManager)
            .hasTimerWithNameAndTagsThat(
                "resource.requests",
                "db", "test",
                "operation", operation
            ),
        (TimerSubject timer) -> timer.hasCountThat().isEqualTo(1),
        (TimerSubject timer) -> timer.hasTotalTimeThat(TimeUnit.NANOSECONDS).isGreaterThan(0),
        (TimerSubject timer) -> timer.hasMaxThat(TimeUnit.NANOSECONDS).isGreaterThan(0),
        (TimerSubject timer) -> timer.hasMeanThat(TimeUnit.NANOSECONDS).isGreaterThan(0)
    );

    Truth.assertAbout(monitoringManagers())
        .that(monitoringManager)
        .hasCounterWithNameAndTagsThat(
            "resource.request.failures",
            "db", "test",
            "operation", operation
        )
        .hasCountThat()
        .isEqualTo(failureCount);
  }

  private static Function<HttpClient, Response> list() {
    return client -> client.get("/widgets");
  }

  private static Function<HttpClient, Response> query() {
    return client -> client.post("/search/widgets", Map.of("query", "test"));
  }

  private static Function<HttpClient, Response> create() {
    return client -> client.post("/widgets", _WidgetInput.builder().name("testCreate").build());
  }

  private static Function<HttpClient, Response> retrieve() {
    return client -> client.get("/widgets/" + ID);
  }

  private static Function<HttpClient, Response> update() {
    return client -> client.put("/widgets/" + ID, _WidgetInput.builder().name("testUpdate").build());
  }

  private static Function<HttpClient, Response> delete() {
    return client -> client.delete("/widgets/" + ID);
  }

  private static Function<HttpClient, Response> upsert() {
    return client -> client.put("/upsert/widgets/" + ID, _WidgetInput.builder().name("testUpsert").build());
  }

  private static Function<HttpClient, Response> createInvalid() {
    return client -> client.post("/widgets", _WidgetInput.builder().name("invalid").build());
  }

  private static Function<HttpClient, Response> updateInvalid() {
    return client -> client.put("/widgets/" + ID, _WidgetInput.builder().name("invalid").build());
  }

  private static Function<HttpClient, Response> upsertInvalid() {
    return client -> client.put("/upsert/widgets/" + ID, _WidgetInput.builder().name("invalid").build());
  }

  /**
   * Returns the operations that should return a "400 Bad Request".
   *
   * @return the operations that should return a "400 Bad Request".
   */
  private static Stream<Arguments> badRequest() {
    return Stream.of(
        Arguments.of("create", createInvalid()),
        Arguments.of("update", updateInvalid()),
        Arguments.of("upsert", upsertInvalid())
    );
  }

  /**
   * Returns the operations that should return a "404 Not Found".
   *
   * @return the operations that should return a "404 Not Found".
   */
  private static Stream<Arguments> notFound() {
    return Stream.of(
        Arguments.of("retrieve", retrieve()),
        Arguments.of("update", update()),
        Arguments.of("delete", delete()),
        Arguments.of("upsert", upsert())
    );
  }

  /**
   * Returns the operations that should return a "403 Forbidden".
   *
   * @return the operations that should return a "403 Forbidden".
   */
  private static Stream<Arguments> forbidden() {
    return Stream.of(
        Arguments.of("list", list()),
        Arguments.of("query", query()),
        Arguments.of("create", create()),
        Arguments.of("retrieve", retrieve()),
        Arguments.of("update", update()),
        Arguments.of("delete", delete()),
        Arguments.of("upsert", upsert())
    );
  }

  /**
   * Returns the operations that should return a "500 Internal Server Error".
   *
   * @return the operations that should return a "500 Internal Server Error".
   */
  private static Stream<Arguments> internalServerErrors() {
    return Stream.of(
        Arguments.of("list", list(), "Error retrieving data from the database"),
        Arguments.of("query", query(), "Error retrieving data from the database"),
        Arguments.of("create", create(), "Error creating data in the database"),
        Arguments.of("retrieve", retrieve(), "Error retrieving data from the database"),
        Arguments.of("update", update(), "Error updating data in the database"),
        Arguments.of("delete", delete(), "Error deleting data from the database"),
        Arguments.of("upsert", upsert(), "Error updating data in the database")
    );
  }

  @Model
  public interface WidgetInput extends PropertyBasedObject<WidgetInput> {

    @Nonnull
    String name();

  }

  @Model
  public interface Widget extends Createable, Updateable, Deleteable, Identifiable<UUID>, PropertyBasedObject<Widget> {

    @Nonnull
    String name();

  }

}
