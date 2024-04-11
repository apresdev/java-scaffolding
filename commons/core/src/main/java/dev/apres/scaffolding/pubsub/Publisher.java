package dev.apres.scaffolding.pubsub;

import javax.annotation.Nonnull;

/**
 * A publisher of a given type of events.
 *
 * @param <E> the type of events published
 */
public interface Publisher<E extends Event> {

  /**
   * Registers a new subscriber to the events emitted by this publisher.
   *
   * @param subscriber the subscriber to notify when new events are published
   */
  void register(@Nonnull Subscriber<E> subscriber);

}
