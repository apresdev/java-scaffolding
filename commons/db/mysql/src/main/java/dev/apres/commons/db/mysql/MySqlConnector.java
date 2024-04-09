package dev.apres.commons.db.mysql;

import javax.annotation.Nonnull;

import dev.apres.commons.db.sql.jdbc.JdbcConnector;

/* default */ class MySqlConnector extends JdbcConnector<MySqlConfig> {

  /* default */ MySqlConnector(@Nonnull MySqlConfig config) {
    super(config);
  }

}
