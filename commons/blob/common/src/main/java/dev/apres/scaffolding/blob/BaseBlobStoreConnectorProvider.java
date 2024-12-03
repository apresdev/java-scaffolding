package dev.apres.scaffolding.blob;

import javax.annotation.Nonnull;
import javax.inject.Inject;

import dev.apres.scaffolding.lifecycle.Terminator;

public abstract class BaseBlobStoreConnectorProvider<C extends BlobStoreConfig> implements BlobStoreConnectorProvider<C> {

  private Terminator terminator;

  @Nonnull
  protected abstract BlobStoreConnector connector(@Nonnull C config);

  @Nonnull
  @Override
  public BlobStoreConnector provide(@Nonnull final C config) {
    final var connector = connector(config);
    connector.register(terminator);
    return connector;
  }

  @Inject
    /* default */ void configure(@Nonnull final Terminator terminator) {
    this.terminator = terminator;
  }

}
