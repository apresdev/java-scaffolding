package dev.apres.scaffolding.blob.s3;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.blob.BlobStoreConnectorProvider;
import dev.apres.scaffolding.blob.BlobStoreModule;
import dev.apres.scaffolding.lifecycle.TerminatorModule;

@Module(
    includes = {
        BlobStoreModule.class,
        TerminatorModule.class,
        _S3Config_Module.class
    }
)
public interface S3Module {

  @Binds
  @IntoMap
  @ClassKey(S3Config.class)
  BlobStoreConnectorProvider<?> bindDynamoDbQueueConnectorProvider(S3ConnectorProvider provider);

}
