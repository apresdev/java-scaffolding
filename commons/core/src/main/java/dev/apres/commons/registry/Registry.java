package dev.apres.scaffolding.registry;

import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

/**
 * A registry is similar to a hash map with a more restrictive API where entries can't be updated and lookups are always expected to find a value.
 *
 * @param <K> the type of the keys in the registry
 * @param <V> the type of the values in the registry
 */
public interface Registry<K, V> extends WriteOnlyRegistry<K, V> {

  /**
   * Retrieves the value for the given {@code key}.
   *
   * <p>This will throw a {@link dev.apres.scaffolding.exception.InvalidArgumentException} if there is no value registered for the key.
   *
   * @param key the key to lookup
   * @return the value for the key
   */
  @Nonnull
  V get(@Nonnull K key);

  /**
   * Retrieves the value for the given {@code key}, or returns a default value if there is no value registered for the key.
   *
   * @param key the key to lookup
   * @param defaultValue the default value to return if the key is not registered
   * @return the registered value, or the default value
   */
  @Nonnull
  V getOrDefault(@Nonnull K key, @Nonnull V defaultValue);

  /**
   * Retrieves the value for the given {@code key}, or registers the value provided by the supplier if the key wasn't registered yet.
   *
   * @param key the key to lookup
   * @param valueBuilder a supplier for the value to register if the key wasn't registered yet
   * @return the already registered value for the key, or the newly registered value
   */
  @Nonnull
  V getOrCreate(@Nonnull K key, @Nonnull Supplier<? extends V> valueBuilder);

  /**
   * Lists the entries in the registry.
   */
  @Nonnull
  Set<Entry<K, V>> entries();

}
