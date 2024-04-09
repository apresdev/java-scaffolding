package io.lavyzon.commons.db.sql.hsqldb;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.lavyzon.commons.db.sql.jdbc.BaseJdbcConnectorProvider;
import io.lavyzon.commons.db.sql.jdbc.JdbcConnector;

@Singleton
/* default */ class HsqlDbConnectorProvider extends BaseJdbcConnectorProvider<HsqlDbConfig> {

  @Inject
  /* default */ HsqlDbConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected JdbcConnector<HsqlDbConfig> connector(@Nonnull HsqlDbConfig config) {
    return new HsqlDbConnector(config);
  }

}
