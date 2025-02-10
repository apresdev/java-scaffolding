package dev.apres.scaffolding.queue;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;
import dev.apres.scaffolding.registry.ServiceFactory;

@Singleton
/* default */ class RegistryBasedQueueConnectorFactory extends ServiceFactory<QueueConfig, QueueConnector> implements QueueConnectorFactory {

  private final ClassRegistry<QueueConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("Queue providers");

  @Inject
  /* default */ RegistryBasedQueueConnectorFactory(final Map<Class<?>, QueueConnectorProvider<?>> providers) {
    super("Queue connector");
    this.registry.registerAll(providers);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends QueueConfig> QueueConnector connector(final C config) {
    return get(config);
  }

  @Nonnull
  @Override
  protected QueueConnector build(@Nonnull QueueConfig key) {
    final var provider = (QueueConnectorProvider<QueueConfig>) this.registry.find(key);
    return provider.provide(key);
  }

}
