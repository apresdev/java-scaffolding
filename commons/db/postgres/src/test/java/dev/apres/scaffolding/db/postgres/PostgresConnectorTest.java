package dev.apres.scaffolding.db.postgres;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;

import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.jdbc.BaseJdbcConnectorTest;
import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;

class PostgresConnectorTest extends BaseJdbcConnectorTest<PostgresConfig> {

  private static final PostgreSQLContainer<?> PG_CONTAINER = new PostgreSQLContainer<>("postgres:latest");
  private static final int PG_PORT = 5432;
  private JdbcConnector<PostgresConfig> connector;

  @BeforeAll
  static void beforeAll() throws Exception {
    PG_CONTAINER.start();
  }

  @BeforeEach
  void beforeEach() throws Exception {
    connector = connector(
        new PostgresConnectorProvider(),
        _PostgresConfig.builder()
            .name("test")
            .host(PG_CONTAINER.getHost())
            .port(PG_CONTAINER.getMappedPort(PG_PORT))
            .username(PG_CONTAINER.getUsername())
            .password(PG_CONTAINER.getPassword())
            .database(PG_CONTAINER.getDatabaseName())
            .build()
    );
  }

  @AfterAll
  static void afterAll() throws Exception {
    PG_CONTAINER.stop();
  }

  @Override
  public SqlDbConnector connector() {
    return connector;
  }

}
