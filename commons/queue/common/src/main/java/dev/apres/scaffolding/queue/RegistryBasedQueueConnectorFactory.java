package dev.apres.scaffolding.queue;

import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;

@Singleton
    /* default */ class RegistryBasedQueueConnectorFactory implements QueueConnectorFactory {

  private final ClassRegistry<QueueConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("Queue providers");

  @Inject
    /* default */ RegistryBasedQueueConnectorFactory(final Map<Class<?>, QueueConnectorProvider<?>> providers) {
    this.registry.registerAll(providers);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends QueueConfig> QueueConnector connector(final C config) {
    final var provider = (QueueConnectorProvider<C>) this.registry.find(config.getClass());

    return provider.provide(config);
  }

}
