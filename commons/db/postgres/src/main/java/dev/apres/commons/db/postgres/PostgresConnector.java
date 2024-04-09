package dev.apres.scaffolding.db.postgres;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.sql.jdbc.JdbcConnector;

/* default */ class PostgresConnector extends JdbcConnector<PostgresConfig> {

  /* default */ PostgresConnector(@Nonnull PostgresConfig config) {
    super(config);
  }

}
