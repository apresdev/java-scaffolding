package dev.apres.scaffolding.db.sql.hsqldb;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;

/* default */ class HsqlDbConnector extends JdbcConnector<HsqlDbConfig> {

  /* default */ HsqlDbConnector(@Nonnull HsqlDbConfig config) {
    super(config);
  }

}
