package dev.apres.scaffolding.registry;

import java.util.Map;
import javax.annotation.Nonnull;

// Internal interface to share the registering logic between Registry and ClassRegistry
interface WriteOnlyRegistry<K, V> {

  /**
   * Registers the provided {@code value} under the given {@code key} in the registry.
   *
   * <p>If there is already a value registered for the key, this will throw an {@link dev.apres.scaffolding.exception.InvalidArgumentException}.
   *
   * @param key the key to register the value under
   * @param value the value to register
   */
  void register(@Nonnull K key, @Nonnull V value);

  /**
   * Registers all the values in the provided map in the registry.
   *
   * <p>If there is already a value registered for one of the keys, this will throw an
   * {@link dev.apres.scaffolding.exception.InvalidArgumentException}.
   *
   * @param entries the entries to register
   */
  void registerAll(@Nonnull Map<? extends K, ? extends V> entries);

}
