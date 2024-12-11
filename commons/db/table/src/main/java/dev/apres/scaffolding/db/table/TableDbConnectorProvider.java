package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.rule.RuleEngine;

public interface TableDbConnectorProvider<C extends TableDbConfig> {

  /**
   * Provides the connector using the given config.
   */
  @Nonnull
  TableDbConnector provide(
      @Nonnull C config,
      @Nonnull RuleEngine<TableFacts, TableFilterDecision> filterEngine,
      @Nonnull RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine
  );

}
