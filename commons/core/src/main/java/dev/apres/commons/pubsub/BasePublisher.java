package dev.apres.scaffolding.pubsub;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simple {@link Publisher} keeping track of the subscribers in a thread-safe way, and notify them when {@link #notify(Event)} is invoked by
 * implementing classes.
 *
 * @param <E> the type of events published
 */
public abstract class BasePublisher<E extends Event> implements Publisher<E> {

  private static final Logger LOG = LoggerFactory.getLogger(BasePublisher.class);

  private final Object lock = new Object();
  private final List<Subscriber<E>> subscribers = Lists.newArrayList();

  @Override
  public void register(@Nonnull Subscriber<E> subscriber) {
    synchronized (lock) {
      subscribers.add(subscriber);
    }
  }

  /**
   * Notifies the subscribers of a new event.
   *
   * @param event the event to publish
   */
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  protected void notify(@Nonnull E event) {
    synchronized (lock) {
      for (Subscriber<E> subscriber : subscribers) {
        try {
          subscriber.onEvent(event);
        } catch (RuntimeException e) {
          LOG.error("Error notifying subscriber {} of event {}", subscriber, event, e);
        }
      }
    }
  }

  protected boolean hasSubscribers() {
    return !subscribers.isEmpty();
  }

}
