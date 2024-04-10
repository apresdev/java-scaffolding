package dev.apres.scaffolding.pubsub;

import javax.annotation.Nonnull;

/**
 * A subscriber to a given type of {@link Event}.
 *
 * @param <E> the type of events consumed
 */
public interface Subscriber<E extends Event> {

  /**
   * Processes a published events.
   *
   * <p>Subscribers registers to a publisher with {@link Publisher#register(Subscriber)} will be notified of new published events via this method.
   *
   * @param event the event to process
   */
  void onEvent(@Nonnull E event);

}
