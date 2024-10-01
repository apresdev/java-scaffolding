package dev.apres.scaffolding.queue;

import javax.annotation.Nonnull;
import javax.inject.Inject;

import dev.apres.scaffolding.lifecycle.Terminator;

public abstract class BaseQueueConnectorProvider<C extends QueueConfig> implements QueueConnectorProvider<C> {

  private Terminator terminator;

  @Nonnull
  protected abstract QueueConnector connector(@Nonnull C config);

  @Nonnull
  @Override
  public QueueConnector provide(@Nonnull final C config) {
    final var connector = connector(config);
    connector.register(terminator);
    return connector;
  }

  @Inject
    /* default */ void configure(@Nonnull final Terminator terminator) {
    this.terminator = terminator;
  }

}
