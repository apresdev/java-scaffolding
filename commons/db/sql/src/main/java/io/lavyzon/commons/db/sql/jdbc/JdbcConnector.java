package io.lavyzon.commons.db.sql.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.micrometer.observation.ObservationRegistry;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import net.ttddyy.observation.tracing.DataSourceObservationListener;

import io.lavyzon.commons.db.DbException;
import io.lavyzon.commons.db.sql.SqlDbConfig;
import io.lavyzon.commons.db.sql.SqlDbConnector;
import io.lavyzon.commons.db.sql.SqlQuery;
import io.lavyzon.commons.db.sql.SqlRecordBuilder;
import io.lavyzon.commons.io.CloseableIterator;
import io.lavyzon.commons.lifecycle.Initializable;
import io.lavyzon.commons.lifecycle.Terminator;
import io.lavyzon.commons.lifecycle.Terminator.Priority;
import io.lavyzon.commons.log.LogAwareSingleton;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.serde.Converter;
import io.lavyzon.commons.tracing.TracingManager;

/**
 * Base {@link SqlDbConnector} using JDBC to connect to the database.
 */
public abstract class JdbcConnector<C extends JdbcConfig> extends LogAwareSingleton implements SqlDbConnector, Initializable {

  private final C config;
  private ObservationRegistry registry;
  private HikariDataSource hikariDataSource;
  private DataSource dataSource;
  private Converter converter;

  protected JdbcConnector(@Nonnull C config) {
    super();
    this.config = config;
  }

  @Override
  public void execute(@Nonnull SqlQuery query) {
    trace("Executing: {}", query);
    try {
      executeWithConnection(connection -> executeWithStatement(connection, query));
    } catch (SQLException e) {
      throw new DbException(SimpleMessage.of("Error executing {}", query), e);
    }
  }

  @Override
  @Nonnull
  public <R> CloseableIterator<R> query(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<? extends R> builder) {
    trace("Querying: {}", query);
    try {
      return new JdbcRecordsIterator<>(dataSource, query, builder, rs -> new JdbcRecordReader(converter, rs));
    } catch (SQLException e) {
      throw new DbException(SimpleMessage.of("Error running {}", query), e);
    }
  }

  @Override
  public void init() {
    HikariConfig hkConfig = new HikariConfig();
    hkConfig.setJdbcUrl(config.jdbcUrl());

    Properties properties = new Properties();
    properties.putAll(config.properties());
    hkConfig.setDataSourceProperties(properties);

    if (config instanceof SqlDbConfig sqlDbConfig) {
      hkConfig.setUsername(sqlDbConfig.username());
      hkConfig.setPassword(sqlDbConfig.password());
    }

    configure(hkConfig, config);
    hkConfig.setPoolName(config.name());
    hikariDataSource = new HikariDataSource(hkConfig);

    if (registry == null) {
      dataSource = hikariDataSource;
    } else {
      DataSourceObservationListener listener = new DataSourceObservationListener(registry);
      dataSource = ProxyDataSourceBuilder.create(hikariDataSource)
          .name(config.name())
          .listener(listener)
          .methodListener(listener)
          .proxyResultSet()
          .build();
    }
  }

  @Override
  public void terminate() {
    if (hikariDataSource != null) {
      hikariDataSource.close();
    }
  }

  @Override
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Priority.LOW);
  }

  @SuppressWarnings("PMD.EmptyMethodInAbstractClassShouldBeAbstract")
  protected void configure(@Nonnull HikariConfig hkConfig, @Nonnull C dbConfig) {
    // no-op
  }

  /* default */ void configure(@Nullable TracingManager tracingManager, @Nonnull Converter converter) {
    if (tracingManager != null) {
      this.registry = tracingManager.registry();
    }
    this.converter = converter;
  }

  private <R> R executeWithConnection(SqlFunction<? super Connection, R> operation) throws SQLException {
    try (Connection connection = dataSource.getConnection()) {
      return operation.apply(connection);
    }
  }

  private boolean executeWithStatement(Connection connection, SqlQuery query) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(query.sql())) {
      query.applyParameters(statement);
      return statement.execute();
    }
  }

  @FunctionalInterface
  private interface SqlFunction<T, R> {

    R apply(T arg) throws SQLException;

  }

}
