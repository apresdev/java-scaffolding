package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;
import javax.inject.Inject;

import dev.apres.scaffolding.lifecycle.Terminator;

public abstract class BaseTableDbConnectorProvider<C extends TableDbConfig> implements TableDbConnectorProvider<C> {

  private Terminator terminator;

  @Nonnull
  protected abstract TableDbConnector connector(@Nonnull C config);

  @Nonnull
  @Override
  public TableDbConnector provide(@Nonnull C config) {
    final TableDbConnector connector = connector(config);
    connector.register(terminator);
    return connector;
  }

  @Inject
    /* default */ void configure(@Nonnull Terminator terminator) {
    this.terminator = terminator;
  }

}
