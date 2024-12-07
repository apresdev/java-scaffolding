package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;
import javax.inject.Inject;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.rule.RuleEngine;

public abstract class BaseTableDbConnectorProvider<C extends TableDbConfig> implements TableDbConnectorProvider<C> {

  private Terminator terminator;

  @Nonnull
  protected abstract TableDbConnector connector(@Nonnull C config, RuleEngine<TableFacts, TableFilterDecision> ruleEngine);

  @Nonnull
  @Override
  public TableDbConnector provide(@Nonnull final C config, RuleEngine<TableFacts, TableFilterDecision> ruleEngine) {
    final var connector = connector(config, ruleEngine);
    connector.register(terminator);
    return connector;
  }

  @Inject
    /* default */ void configure(@Nonnull final Terminator terminator) {
    this.terminator = terminator;
  }

}
