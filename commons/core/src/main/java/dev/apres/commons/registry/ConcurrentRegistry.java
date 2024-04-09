package dev.apres.scaffolding.registry;

import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

/**
 * {@link Registry} implementation based on a {@link java.util.concurrent.ConcurrentHashMap}.
 *
 * @param <K> the type of the keys in the registry
 * @param <V> the type of the values in the registry
 */
public class ConcurrentRegistry<K, V> extends BaseConcurrentRegistry<K, V> implements Registry<K, V> {

  /**
   * Creates a new registry with the given name.
   *
   * <p>The name is used in exception messages to easily identify where errors come from when a looked up key can't be found, or a key is
   * registered multiple times.
   *
   * @param name the name of the registry
   */
  public ConcurrentRegistry(@Nonnull String name) {
    super(name);
  }

  @Nonnull
  @Override
  public V get(@Nonnull K key) {
    V value = content().get(key);
    assertNonNullValue(key, value);
    return value;
  }

  @Nonnull
  @Override
  public V getOrDefault(@Nonnull K key, @Nonnull V defaultValue) {
    return content().getOrDefault(key, defaultValue);
  }

  @Nonnull
  @Override
  public V getOrCreate(@Nonnull K key, @Nonnull Supplier<? extends V> valueBuilder) {
    return content().computeIfAbsent(key, k -> valueBuilder.get());
  }

  @Nonnull
  @Override
  public Set<Entry<K, V>> entries() {
    return content().entrySet();
  }

}
