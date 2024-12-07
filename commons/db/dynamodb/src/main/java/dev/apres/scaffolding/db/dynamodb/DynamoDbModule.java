package dev.apres.scaffolding.db.dynamodb;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.scaffolding.db.table.TableChangeEventParser;
import dev.apres.scaffolding.db.table.TableDbConnectorProvider;
import dev.apres.scaffolding.db.table.TableDbModule;
import dev.apres.scaffolding.serde.jackson.json.JsonModule;

@Module(
    includes = {
        TableDbModule.class,
        JsonModule.class,
        _DynamoDbConfig_Module.class
    }
)
public interface DynamoDbModule {

  @Binds
  @IntoMap
  @ClassKey(DynamoDbConfig.class)
  TableDbConnectorProvider<?> bindDynamoDbTableDbConnectorProvider(DynamoDbConnectorProvider provider);

  @Binds
  @DynamoDb
  TableChangeEventParser bindDynamoDbChangeEventParser(DynamoDbChangeEventParser provider);

  @Qualifier
  @interface DynamoDb {}

}
