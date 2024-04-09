package dev.apres.commons.db.postgres;

import javax.annotation.Nonnull;

import dev.apres.commons.db.sql.jdbc.JdbcConnector;

/* default */ class PostgresConnector extends JdbcConnector<PostgresConfig> {

  /* default */ PostgresConnector(@Nonnull PostgresConfig config) {
    super(config);
  }

}
