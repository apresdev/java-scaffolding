package dev.apres.scaffolding.db.mysql;

import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.jdbc.BaseJdbcConnectorTest;
import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;
import dev.apres.scaffolding.message.Messages;

@Testcontainers
class MySqlConnectorTest extends BaseJdbcConnectorTest<MySqlConfig> {

  private static final MySQLContainer<?> MYSQL_CONTAINER = new MySQLContainer<>("mysql:latest");
  private static final int MYSQL_PORT = 3306;

  private JdbcConnector<MySqlConfig> connector;

  @BeforeAll
  static void beforeAll() throws Exception {
    MYSQL_CONTAINER.start();
  }

  @BeforeEach
  void beforeEach() throws Exception {
    connector = connector(
        new MySqlConnectorProvider(),
        _MySqlConfig.builder()
            .name("test")
            .host(MYSQL_CONTAINER.getHost())
            .port(MYSQL_CONTAINER.getMappedPort(MYSQL_PORT))
            .username(MYSQL_CONTAINER.getUsername())
            .password(MYSQL_CONTAINER.getPassword())
            .database(MYSQL_CONTAINER.getDatabaseName())
            .build()
    );
  }

  @AfterAll
  static void afterAll() throws Exception {
    MYSQL_CONTAINER.stop();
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
    return false;
  }

  @Override
  public String uuidType() {
    return "binary(16)";
  }

  @Override
  public String uuidInsert() {
    return "UUID_TO_BIN(?)";
  }

  @Override
  public SqlParameter<?> uuidParameter(UUID uuid) {
    return SqlParameter.string(uuid.toString());
  }

  @Override
  public String uuidSelect(String column) {
    return Messages.format("BIN_TO_UUID({})", column);
  }

}
