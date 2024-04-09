package io.lavyzon.commons.db.duckdb;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.lavyzon.commons.db.sql.jdbc.BaseJdbcConnectorProvider;
import io.lavyzon.commons.db.sql.jdbc.JdbcConnector;

@Singleton
/* default */ class DuckDbConnectorProvider extends BaseJdbcConnectorProvider<DuckDbConfig> {

  @Inject
  /* default */ DuckDbConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected JdbcConnector<DuckDbConfig> connector(@Nonnull DuckDbConfig config) {
    return new DuckDbConnector(config);
  }

}
