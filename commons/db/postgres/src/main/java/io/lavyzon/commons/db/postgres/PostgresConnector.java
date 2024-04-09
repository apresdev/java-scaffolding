package io.lavyzon.commons.db.postgres;

import javax.annotation.Nonnull;

import io.lavyzon.commons.db.sql.jdbc.JdbcConnector;

/* default */ class PostgresConnector extends JdbcConnector<PostgresConfig> {

  /* default */ PostgresConnector(@Nonnull PostgresConfig config) {
    super(config);
  }

}
