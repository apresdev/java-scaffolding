package dev.apres.commons.registry;

import java.util.concurrent.atomic.AtomicReference;

import dev.apres.commons.message.SimpleMessage;
import dev.apres.commons.util.Check;

/**
 * {@link SingletonRegistry} based on an {@link java.util.concurrent.atomic.AtomicReference}.
 *
 * @param <V> the type of the singleton
 */
public class AtomicReferenceSingletonRegistry<V> implements SingletonRegistry<V> {

  private final String name;
  private final AtomicReference<V> singleton = new AtomicReference<>();

  public AtomicReferenceSingletonRegistry(String name) {
    super();
    this.name = name;
  }

  @Override
  public void register(V value) {
    Check.that(singleton.compareAndSet(null, value))
        .otherwise(() -> SimpleMessage.of(
            "Singleton value for '{}' is already set to {}, can't update it to {}",
            name,
            singleton.get(),
            value
        ));
  }

  @Override
  public V get() {
    V value = singleton.get();
    Check.that(value != null)
        .otherwise(() -> SimpleMessage.of("Singleton value for '{}' is not set", name));
    return value;
  }

}
