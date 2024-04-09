package io.lavyzon.commons.db.mysql;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.lavyzon.commons.db.sql.jdbc.BaseJdbcConnectorProvider;
import io.lavyzon.commons.db.sql.jdbc.JdbcConnector;

@Singleton
/* default */ class MySqlConnectorProvider extends BaseJdbcConnectorProvider<MySqlConfig> {

  @Inject
  /* default */ MySqlConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected JdbcConnector<MySqlConfig> connector(@Nonnull MySqlConfig config) {
    return new MySqlConnector(config);
  }

}
