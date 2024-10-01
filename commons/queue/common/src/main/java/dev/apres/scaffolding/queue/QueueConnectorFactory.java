package dev.apres.scaffolding.queue;

public interface QueueConnectorFactory {

  /**
   * Provides the connector for the given config.
   */
  <C extends QueueConfig> QueueConnector connector(C config);

  /**
   * Provides the connector for the given named config nested under the provided config.
   *
   * @see dev.apres.scaffolding.config.common.InheritedConfig#child(String)
   */
  @SuppressWarnings("unchecked")
  default <C extends QueueConfig> QueueConnector connector(final C config, final String name) {
    return connector((C) config.child(name));
  }

}
