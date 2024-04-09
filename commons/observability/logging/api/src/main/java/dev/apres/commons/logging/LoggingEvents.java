package dev.apres.commons.logging;

import dev.apres.commons.pubsub.Publisher;
import dev.apres.commons.registry.AtomicReferenceSingletonRegistry;
import dev.apres.commons.registry.SingletonRegistry;

public final class LoggingEvents {

  public static final SingletonRegistry<Publisher<LoggingEvent>> PUBLISHER = new AtomicReferenceSingletonRegistry<>("Logging event publisher");

  private LoggingEvents() {
    throw new AssertionError();
  }

}
