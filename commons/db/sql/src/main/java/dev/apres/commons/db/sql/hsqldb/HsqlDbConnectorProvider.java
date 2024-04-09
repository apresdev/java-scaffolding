package dev.apres.scaffolding.db.sql.hsqldb;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.sql.jdbc.BaseJdbcConnectorProvider;
import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;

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
