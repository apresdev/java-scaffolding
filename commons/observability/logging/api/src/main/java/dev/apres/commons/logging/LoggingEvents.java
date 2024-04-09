package io.lavyzon.commons.logging;

import io.lavyzon.commons.pubsub.Publisher;
import io.lavyzon.commons.registry.AtomicReferenceSingletonRegistry;
import io.lavyzon.commons.registry.SingletonRegistry;

public final class LoggingEvents {

  public static final SingletonRegistry<Publisher<LoggingEvent>> PUBLISHER = new AtomicReferenceSingletonRegistry<>("Logging event publisher");

  private LoggingEvents() {
    throw new AssertionError();
  }

}
