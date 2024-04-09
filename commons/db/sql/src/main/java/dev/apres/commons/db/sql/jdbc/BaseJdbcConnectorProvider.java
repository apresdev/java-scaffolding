package dev.apres.scaffolding.db.sql.jdbc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.tracing.TracingManager;

public abstract class BaseJdbcConnectorProvider<C extends JdbcConfig> implements JdbcConnectorProvider<C> {

  private Terminator terminator;
  private TracingManager tracingManager;
  private Converter converter;

  @Nonnull
  protected abstract JdbcConnector<C> connector(@Nonnull C config);

  @Nonnull
  @Override
  public SqlDbConnector provide(@Nonnull C config) {
    JdbcConnector<C> connector = connector(config);
    connector.register(terminator);
    connector.configure(tracingManager, converter);
    return connector;
  }

  @Inject
  /* default */ void configure(@Nonnull Terminator terminator, @Nullable TracingManager tracingManager, @Nonnull Converter converter) {
    this.terminator = terminator;
    this.tracingManager = tracingManager;
    this.converter = converter;
  }

}
