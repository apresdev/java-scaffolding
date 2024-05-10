package dev.apres.scaffolding.db.table;

public interface TableDbConnectorFactory {

  /**
   * Provides the connector for the given config.
   */
  <C extends TableDbConfig> TableDbConnector connector(C config);

  /**
   * Provides the connector for the given named config nested under the provided config.
   *
   * @see dev.apres.scaffolding.config.common.InheritedConfig#child(String)
   */
  @SuppressWarnings("unchecked")
  default <C extends TableDbConfig> TableDbConnector connector(final C config, final String name) {
    return connector((C) config.child(name));
  }

}
