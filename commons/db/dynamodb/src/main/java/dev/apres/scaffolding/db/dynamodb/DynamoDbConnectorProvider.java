package dev.apres.scaffolding.db.dynamodb;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.annotations.VisibleForTesting;

import dev.apres.scaffolding.db.table.BaseTableDbConnectorProvider;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.util.Check;

@Singleton
    /* default */ class DynamoDbConnectorProvider extends BaseTableDbConnectorProvider<DynamoDbConfig> {

  @VisibleForTesting
  Serde serde;

  private MonitoringManager monitoringManager;

  @Inject
    /* default */ DynamoDbConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected TableDbConnector connector(
      @Nonnull final DynamoDbConfig config,
      @Nonnull final RuleEngine<TableFacts, TableFilterDecision> ruleEngine
  ) {
    Check.notNull(config, "config");
    Check.notNull(ruleEngine, "ruleEngine");

    final var connector = new DynamoDbConnector(
        config,
        monitoringManager,
        ruleEngine
    );
    connector.configure(serde);
    connector.init();

    return connector;
  }

  @Inject
    /* default */ void configure(
      @Json final Serde serde,
      @Nonnull final MonitoringManager monitoringManager
  ) {
    this.serde = serde;
    this.monitoringManager = monitoringManager;
  }

}
