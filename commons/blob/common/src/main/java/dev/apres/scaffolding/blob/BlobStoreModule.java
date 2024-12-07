package dev.apres.scaffolding.blob;

import java.util.Map;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

@Module
public interface BlobStoreModule {

  @Binds
  BlobStoreConnectorFactory bindRegistryBasedQueueConnectorFactory(RegistryBasedBlobStoreConnectorFactory factory);

  @Multibinds
  Map<Class<?>, BlobStoreConnectorProvider<?>> multiBindBlobConnectorProvider();

}
