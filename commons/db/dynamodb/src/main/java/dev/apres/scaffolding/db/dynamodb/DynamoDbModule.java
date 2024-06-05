package dev.apres.scaffolding.db.dynamodb;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.table.TableDbConnectorProvider;
import dev.apres.scaffolding.db.table.TableDbModule;

@Module(includes = { TableDbModule.class, _DynamoDbConfig_Module.class })
public interface DynamoDbModule {

  @Binds
  @IntoMap
  @ClassKey(DynamoDbConfig.class)
  TableDbConnectorProvider<?> bindDynamoDbTableDbConnectorProvider(DynamoDbConnectorProvider provider);

}
