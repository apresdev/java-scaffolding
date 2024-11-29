package dev.apres.scaffolding.blob;

public interface BlobStoreConnectorFactory {

  /**
   * Provides the connector for the given config.
   */
  <C extends BlobStoreConfig> BlobStoreConnector connector(C config);

  /**
   * Provides the connector for the given named config nested under the provided config.
   *
   * @see dev.apres.scaffolding.config.common.InheritedConfig#child(String)
   */
  @SuppressWarnings("unchecked")
  default <C extends BlobStoreConfig> BlobStoreConnector connector(final C config, final String name) {
    return connector((C) config.child(name));
  }

}
