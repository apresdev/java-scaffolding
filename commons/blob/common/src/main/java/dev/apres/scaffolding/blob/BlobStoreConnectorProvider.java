package dev.apres.scaffolding.blob;

import javax.annotation.Nonnull;

public interface BlobStoreConnectorProvider<C extends BlobStoreConfig> {

  /**
   * Provides the connector using the given config.
   */
  @Nonnull
  BlobStoreConnector provide(@Nonnull C config);

}
