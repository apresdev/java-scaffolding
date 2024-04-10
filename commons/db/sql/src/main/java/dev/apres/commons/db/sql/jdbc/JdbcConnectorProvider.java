package dev.apres.scaffolding.db.sql.jdbc;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.DbConfig;
import dev.apres.scaffolding.db.sql.SqlDbConnector;

/**
 * Provides a {@link SqlDbConnector} implementation for a given config.
 */
@FunctionalInterface
public interface JdbcConnectorProvider<C extends JdbcConfig> {

  /**
   * Provides the connector using the given config.
   */
  @Nonnull
  SqlDbConnector provide(@Nonnull C config);

  /**
   * DO NOT USE, use {@link JdbcConnectorProvider#provide(JdbcConfig)}.
   */
  @Nonnull
  @SuppressWarnings("unchecked")
  @Deprecated
  default SqlDbConnector get(@Nonnull DbConfig config) {
    return provide((C) config);
  }

}
