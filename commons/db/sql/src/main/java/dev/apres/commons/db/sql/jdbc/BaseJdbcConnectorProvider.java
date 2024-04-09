package io.lavyzon.commons.db.sql.jdbc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import io.lavyzon.commons.db.sql.SqlDbConnector;
import io.lavyzon.commons.lifecycle.Terminator;
import io.lavyzon.commons.serde.Converter;
import io.lavyzon.commons.tracing.TracingManager;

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
