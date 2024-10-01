package dev.apres.scaffolding.queue;

import javax.annotation.Nonnull;

public interface QueueConnectorProvider<C extends QueueConfig> {

  /**
   * Provides the connector using the given config.
   */
  @Nonnull
  QueueConnector provide(@Nonnull C config);

}
