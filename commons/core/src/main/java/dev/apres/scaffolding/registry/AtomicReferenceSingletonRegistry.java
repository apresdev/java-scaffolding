package dev.apres.scaffolding.registry;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/**
 * {@link SingletonRegistry} based on an {@link java.util.concurrent.atomic.AtomicReference}.
 *
 * @param <V> the type of the singleton
 */
public class AtomicReferenceSingletonRegistry<V> implements SingletonRegistry<V> {

  private final String name;
  private final AtomicReference<V> singleton = new AtomicReference<>();

  public AtomicReferenceSingletonRegistry(@Nonnull String name) {
    super();
    this.name = name;
  }

  @Override
  public void register(@Nonnull V value) {
    Check.that(singleton.compareAndSet(null, value))
        .otherwise(() -> SimpleMessage.of(
            "Singleton value for '{}' is already set to {}, can't update it to {}",
            name,
            singleton.get(),
            value
        ));
  }

  @Override
  @Nonnull
  public V get() {
    V value = singleton.get();
    Check.that(value != null)
        .otherwise(() -> SimpleMessage.of("Singleton value for '{}' is not set", name));
    return value;
  }

  @Override
  @Nonnull
  public V getOrDefault(@Nonnull Supplier<? extends V> defaultValue) {
    V value = singleton.get();
    return value == null ? defaultValue.get() : value;
  }

}
