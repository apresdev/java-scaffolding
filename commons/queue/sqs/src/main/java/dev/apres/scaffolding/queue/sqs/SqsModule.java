package dev.apres.scaffolding.queue.sqs;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.queue.QueueConnectorProvider;
import dev.apres.scaffolding.queue.QueueModule;

@Module(
    includes = {
        QueueModule.class,
        _SqsConfig_Module.class
    }
)
public interface SqsModule {

  @Binds
  @IntoMap
  @ClassKey(SqsConfig.class)
  QueueConnectorProvider<?> bindDynamoDbQueueConnectorProvider(SqsConnectorProvider provider);

}
