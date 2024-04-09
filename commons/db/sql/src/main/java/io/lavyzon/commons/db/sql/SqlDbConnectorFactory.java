package io.lavyzon.commons.db.sql;

import io.lavyzon.commons.db.DbConfig;

/**
 * Factory for {@link SqlDbConnector} caching instances based on the configuration used.
 */
public interface SqlDbConnectorFactory {

  /**
   * Provides the connector for the given config.
   */
  <C extends DbConfig> SqlDbConnector connector(C config);

  /**
   * Provides the connector for the given named config nested under the provided config.
   *
   * @see io.lavyzon.commons.config.common.InheritedConfig#child(String)
   */
  default <C extends DbConfig> SqlDbConnector connector(C config, String name) {
    return connector(config.child(name));
  }

}
