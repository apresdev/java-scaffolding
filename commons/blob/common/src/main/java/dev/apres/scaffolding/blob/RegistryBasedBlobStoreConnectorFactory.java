package dev.apres.scaffolding.blob;

import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;

@Singleton
    /* default */ class RegistryBasedBlobStoreConnectorFactory implements BlobStoreConnectorFactory {

  private final ClassRegistry<BlobStoreConnectorProvider<?>> registry = new ConcurrentClassRegistry<>("Blob providers");

  @Inject
    /* default */ RegistryBasedBlobStoreConnectorFactory(final Map<Class<?>, BlobStoreConnectorProvider<?>> providers) {
    this.registry.registerAll(providers);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <C extends BlobStoreConfig> BlobStoreConnector connector(final C config) {
    final var provider = (BlobStoreConnectorProvider<C>) this.registry.find(config.getClass());

    return provider.provide(config);
  }

}
