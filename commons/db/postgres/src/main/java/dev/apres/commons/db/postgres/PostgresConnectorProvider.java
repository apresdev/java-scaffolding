package dev.apres.commons.db.postgres;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.commons.db.sql.jdbc.BaseJdbcConnectorProvider;
import dev.apres.commons.db.sql.jdbc.JdbcConnector;

@Singleton
/* default */ class PostgresConnectorProvider extends BaseJdbcConnectorProvider<PostgresConfig> {

  @Inject
  /* default */ PostgresConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected JdbcConnector<PostgresConfig> connector(@Nonnull PostgresConfig config) {
    return new PostgresConnector(config);
  }

}
