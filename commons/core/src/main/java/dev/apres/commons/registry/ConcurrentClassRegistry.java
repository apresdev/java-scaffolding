package dev.apres.scaffolding.registry;

import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * {@link ClassRegistry} implementation based on a {@link java.util.concurrent.ConcurrentHashMap}.
 *
 * @param <V> the type of the values in the registry
 */
public class ConcurrentClassRegistry<V> extends BaseConcurrentRegistry<Class<?>, V> implements ClassRegistry<V> {

  private final V defaultValue;

  /**
   * Creates a new registry with the given name.
   *
   * <p>The name is used in exception messages to easily identify where errors come from when a looked up key can't be found, or a key is
   * registered multiple times.
   *
   * @param name the name of the registry
   */
  public ConcurrentClassRegistry(@Nonnull String name) {
    this(name, null);
  }

  /**
   * Creates a new registry with the given name and a default value when no match can be found in the registry.
   *
   * <p>The name is used in exception messages to easily identify where errors come from when a looked up key can't be found, or a key is
   * registered multiple times.
   *
   * @param name the name of the registry
   * @param defaultValue the default value to provide when no match can be found in the registry
   */
  public ConcurrentClassRegistry(@Nonnull String name, @Nullable V defaultValue) {
    super(name);
    this.defaultValue = defaultValue;
  }

  @Override
  @Nonnull
  public V find(@Nonnull Object target) {
    return find(target.getClass());
  }

  @Nonnull
  @Override
  public V find(@Nonnull Class<?> type) {
    return content().computeIfAbsent(type, this::lookup);
  }

  private V lookup(Class<?> type) {
    Entry<Class<?>, V> found = null;
    for (Entry<Class<?>, V> entry : content().entrySet()) {
      Class<?> key = entry.getKey();
      // find the most specific entry in the registered values that the looked up type implements or extends
      // if the entry
      if (key.isAssignableFrom(type) && (found == null || found.getKey().isAssignableFrom(key))) {
        found = entry;
      }
    }
    if (found == null) {
      assertNonNullValue(type, defaultValue);
      return defaultValue;
    }
    return found.getValue();
  }

}
