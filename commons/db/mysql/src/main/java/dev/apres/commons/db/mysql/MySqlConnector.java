package dev.apres.scaffolding.db.mysql;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;

/* default */ class MySqlConnector extends JdbcConnector<MySqlConfig> {

  /* default */ MySqlConnector(@Nonnull MySqlConfig config) {
    super(config);
  }

}
