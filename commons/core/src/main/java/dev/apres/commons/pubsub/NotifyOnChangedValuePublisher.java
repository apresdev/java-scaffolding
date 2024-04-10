package dev.apres.scaffolding.pubsub;

import java.util.function.BiFunction;
import javax.annotation.Nonnull;

/**
 * Simple publisher notifying subscribers when the value it tracks is modified.
 *
 * @param <V> the type of the value tracked
 * @param <E> the type of events published
 */
public class NotifyOnChangedValuePublisher<V, E extends Event> extends BasePublisher<E> {

  private final Object lock = new Object();
  private V value;

  public NotifyOnChangedValuePublisher(@Nonnull V value) {
    super();
    this.value = value;
  }

  @Nonnull
  public V value() {
    return value;
  }

  /**
   * Tread-safely updates of the value tracked by this object, and notifies the subscribers if the new value is not the same as the current value.
   *
   * @param newValue the new value
   * @param event the event to publish if the value is changed
   */
  @SuppressWarnings("PMD.CompareObjectsWithEquals")
  public void update(@Nonnull V newValue, @Nonnull BiFunction<? super V, ? super V, ? extends E> event) {
    V oldValue = null;
    synchronized (lock) {
      if (value != newValue) {
        oldValue = value;
        this.value = newValue;
      }
    }
    if (oldValue != null) {
      notify(event.apply(oldValue, newValue));
    }
  }

}
