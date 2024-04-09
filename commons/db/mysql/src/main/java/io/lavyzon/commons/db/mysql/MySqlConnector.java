package io.lavyzon.commons.db.mysql;

import javax.annotation.Nonnull;

import io.lavyzon.commons.db.sql.jdbc.JdbcConnector;

/* default */ class MySqlConnector extends JdbcConnector<MySqlConfig> {

  /* default */ MySqlConnector(@Nonnull MySqlConfig config) {
    super(config);
  }

}
