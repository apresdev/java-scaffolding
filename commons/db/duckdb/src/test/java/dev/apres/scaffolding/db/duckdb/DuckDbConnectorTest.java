package dev.apres.scaffolding.db.duckdb;

import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.jdbc.BaseJdbcConnectorTest;

class DuckDbConnectorTest extends BaseJdbcConnectorTest<DuckDbConfig> {

  @TempDir
  private Path tmp;

  private SqlDbConnector connector;

  @BeforeEach
  void beforeEach() throws Exception {
    connector = connector(new DuckDbConnectorProvider(), _DuckDbConfig.builder()
        .name("test")
        .path(tmp.resolve("duck.db").toString())
        .build());
  }

  @Override
  public SqlDbConnector connector() {
    return connector;
  }

  @Override
  public boolean supportsStruct() {
    return true;
  }

  @Override
  public SqlParameter<?> uuidParameter(UUID uuid) {
    // todo remove once https://github.com/duckdb/duckdb/issues/10914 is fixed
    return SqlParameter.string(uuid.toString());
  }

}
