package dev.apres.scaffolding.db.dynamodb;

import javax.annotation.Nonnull;
import javax.inject.Singleton;

import dev.apres.scaffolding.db.table.BaseTableDbConnectorProvider;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.util.Check;

@Singleton
    /* default */ class DynamoDbConnectorProvider extends BaseTableDbConnectorProvider<DynamoDbConfig> {

  @Nonnull
  @Override
  protected TableDbConnector connector(@Nonnull DynamoDbConfig config) {
    Check.notNull(config, "config");
    return new DynamoDbConnector(config);
  }

}
