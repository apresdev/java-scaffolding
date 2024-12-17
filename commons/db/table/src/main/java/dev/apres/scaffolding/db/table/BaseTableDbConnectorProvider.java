package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;
import javax.inject.Inject;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.rule.RuleEngine;

public abstract class BaseTableDbConnectorProvider<C extends TableDbConfig> implements TableDbConnectorProvider<C> {

  private Terminator terminator;

  @Nonnull
  protected abstract TableDbConnector connector(
      @Nonnull C config,
      @Nonnull RuleEngine<TableFacts, TableFilterDecision> filterEngine,
      @Nonnull RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine
  );

  @Nonnull
  @Override
  public TableDbConnector provide(
      @Nonnull final C config,
      @Nonnull final RuleEngine<TableFacts, TableFilterDecision> filterEngine,
      @Nonnull final RuleEngine<TableFacts, TableFieldAccessDecision> fieldAccessEngine
  ) {
    final var connector = connector(config, filterEngine, fieldAccessEngine);
    connector.register(terminator);
    return connector;
  }

  @Inject
    /* default */ void configure(@Nonnull final Terminator terminator) {
    this.terminator = terminator;
  }

}
