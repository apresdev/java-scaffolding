package dev.apres.scaffolding.registry;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.log.LogAwareSingleton;

/**
 * Factory caching services (or any type of objects) based on a key, building a new instance if the key is not already in the cache.
 */
public abstract class ServiceFactory<K, V> {

  private final Registry<K, V> services;

  public ServiceFactory(@Nonnull String name) {
    super();
    services = new ConcurrentRegistry<>(name);
  }

  /**
   * Builds a new instance for the given key.
   *
   * <p>Note that implementations do not need to invoke {@link Initializable#init()} when building new instances, this base class will take care of
   * the invocation.
   */
  @Nonnull
  protected abstract V build(@Nonnull K key);

  /**
   * Retrieves the service for the given key, building it if necessary.
   */
  public V get(K key) {
    return services.getOrCreate(key, () -> LogAwareSingleton.build(() -> buildAndInit(key)));
  }

  private V buildAndInit(K key) {
    V service = build(key);
    if (service instanceof Initializable initializable) {
      initializable.init();
    }
    return service;
  }

}
