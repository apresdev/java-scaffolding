package dev.apres.scaffolding.registry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

abstract class BaseConcurrentRegistry<K, V> implements WriteOnlyRegistry<K, V> {

  private final String name;
  private final Map<K, V> content = new ConcurrentHashMap<>();

  /* default */ BaseConcurrentRegistry(@Nonnull String name) {
    super();
    this.name = name;
  }

  @Override
  public void register(@Nonnull K key, @Nonnull V value) {
    V previous = content.putIfAbsent(key, value);
    Check.that(previous == null)
        .otherwise(() -> SimpleMessage.of("Registry '{}' already has a registered value for {}: {}", name, key, previous));
  }

  @Override
  public void registerAll(@Nonnull Map<? extends K, ? extends V> entries) {
    entries.forEach(this::register);
  }

  /* default */ void assertNonNullValue(@Nonnull K key, @Nullable V value) {
    Check.that(value != null)
        .otherwise(() -> SimpleMessage.of("Value for key '{}' is not registered in '{}'", key, name));
  }

  /* default */ Map<K, V> content() {
    return content;
  }

}
