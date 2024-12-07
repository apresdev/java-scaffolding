package dev.apres.scaffolding.queue;

import java.util.Map;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

@Module
public interface QueueModule {

  @Binds
  QueueConnectorFactory bindRegistryBasedQueueConnectorFactory(RegistryBasedQueueConnectorFactory factory);

  @Multibinds
  Map<Class<?>, QueueConnectorProvider<?>> multiBindQueueConnectorProvider();

}
