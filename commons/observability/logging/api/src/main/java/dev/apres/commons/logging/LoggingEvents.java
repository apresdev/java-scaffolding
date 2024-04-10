package dev.apres.scaffolding.logging;

import dev.apres.scaffolding.pubsub.Publisher;
import dev.apres.scaffolding.registry.AtomicReferenceSingletonRegistry;
import dev.apres.scaffolding.registry.SingletonRegistry;

public final class LoggingEvents {

  public static final SingletonRegistry<Publisher<LoggingEvent>> PUBLISHER = new AtomicReferenceSingletonRegistry<>("Logging event publisher");

  private LoggingEvents() {
    throw new AssertionError();
  }

}
