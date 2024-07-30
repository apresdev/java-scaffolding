package dev.apres.scaffolding.db.starrocks;

import java.util.UUID;
import javax.inject.Singleton;

import com.google.common.base.Joiner;
import dagger.Component;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Testcontainers;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.jdbc.BaseJdbcConnectorTest;
import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;

@Testcontainers
class StarRocksConnectorTest extends BaseJdbcConnectorTest<StarRocksConfig> {

  private static final int STAR_ROCKS_PORT = 9030;
  private static final GenericContainer<?> STAR_ROCKS_CONTAINER = new GenericContainer<>("starrocks/allin1-ubuntu:latest")
      .withExposedPorts(STAR_ROCKS_PORT)
      .waitingFor(Wait.forSuccessfulCommand("grep \"Received first heartbeat\" starrocks/be/log/be.INFO"));

  private static Serde json;
  private JdbcConnector<StarRocksConfig> connector;

  @BeforeAll
  static void beforeAll() throws Exception {
    json = DaggerStarRocksConnectorTest_JsonComponent.create().json();
    TestWithJacksonPolymorphism.clearPolymorphicRegistry();
    STAR_ROCKS_CONTAINER.start();
    JdbcConnector<StarRocksConfig> starRocksConnector = LogAwareSingleton.build(() -> (JdbcConnector<StarRocksConfig>) new StarRocksConnector(
        _StarRocksConfig.builder()
            .name("test")
            .host(STAR_ROCKS_CONTAINER.getHost())
            .port(STAR_ROCKS_CONTAINER.getMappedPort(STAR_ROCKS_PORT))
            .username("root")
            .database("information_schema")
            .build(),
        null
    ));
    starRocksConnector.init();
    starRocksConnector.execute("CREATE DATABASE test");
    starRocksConnector.terminate();
  }

  @BeforeEach
  void beforeEach() throws Exception {
    connector = connector(
        new StarRocksConnectorProvider(json),
        _StarRocksConfig.builder()
            .name("test")
            .host(STAR_ROCKS_CONTAINER.getHost())
            .port(STAR_ROCKS_CONTAINER.getMappedPort(STAR_ROCKS_PORT))
            .username("root")
            .database("test")
            .build()
    );
  }

  @AfterAll
  static void afterAll() throws Exception {
    STAR_ROCKS_CONTAINER.stop();
  }

  @Override
  public SqlDbConnector connector() {
    return connector;
  }

  @Override
  public boolean supportsMillis() {
    return false;
  }

  @Override
  public boolean supportsTimezone() {
    return false;
  }

  @Override
  public boolean supportsArray() {
    return true;
  }

  @Override
  public boolean supportsStruct() {
    return true;
  }

  @Override
  public String rewriteType(String type) {
    return switch (type) {
      case "TIMESTAMP", "TIME" -> "DATETIME";
      case "REAL", "DOUBLE PRECISION" -> "DOUBLE";
      default -> type;
    };
  }

  @Override
  public String arrayType(String type) {
    return Messages.format("ARRAY<{}>", rewriteType(type));
  }

  @Override
  public String arrayValue(String... elements) {
    return Messages.format("[{}]", Joiner.on(", ").join(elements));
  }

  @Override
  public String structValue(String key, Object value, Object... rest) {
    StringBuilder sb = new StringBuilder(32);
    sb.append("named_struct(").append(key).append(',').append(value);
    for (int i = 0; i < rest.length; i += 2) {
      sb.append(',').append(rest[i]).append(',').append(rest[i + 1]);
    }
    sb.append(')');
    return sb.toString();
  }

  @Override
  public String listAgg() {
    return "array_agg";
  }

  @Override
  public String uuidType() {
    return "VARCHAR(36)";
  }

  @Override
  public SqlParameter<?> uuidParameter(UUID uuid) {
    return SqlParameter.string(uuid.toString());
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JsonModule.class,
          DatesModule.class
      }
  )
  interface JsonComponent {

    @Json
    Serde json();

  }

}
