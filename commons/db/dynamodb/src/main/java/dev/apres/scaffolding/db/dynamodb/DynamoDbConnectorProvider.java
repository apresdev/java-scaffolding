package dev.apres.scaffolding.db.dynamodb;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.annotations.VisibleForTesting;

import dev.apres.scaffolding.db.table.BaseTableDbConnectorProvider;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.util.Check;

@Singleton
    /* default */ class DynamoDbConnectorProvider extends BaseTableDbConnectorProvider<DynamoDbConfig> {

  @VisibleForTesting
  Serde serde;

  @Inject
    /* default */ DynamoDbConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected TableDbConnector connector(@Nonnull final DynamoDbConfig config) {
    Check.notNull(config, "config");
    final var connector = new DynamoDbConnector(config);
    connector.configure(serde);
    connector.init();

    return connector;
  }

  @Inject
    /* default */ void configure(
      @Json final Serde serde
  ) {
    this.serde = serde;
  }

}
