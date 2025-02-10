package dev.apres.scaffolding.db.sql.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.sql.DataSource;

import com.google.common.collect.Iterables;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.micrometer.observation.ObservationRegistry;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import net.ttddyy.observation.tracing.DataSourceObservationListener;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlDbConfig;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.io.CloseableIterator;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.tracing.TracingManager;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.unit.DurationUnit;

/**
 * Base {@link SqlDbConnector} using JDBC to connect to the database.
 */
@SuppressWarnings("PMD.ExcessiveImports")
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
  public void execute(@Nonnull SqlQuery query, @Nonnull Iterable<String> initQueries) {
    if (Iterables.isEmpty(initQueries)) {
      execute(query);
    } else {
      try {
        executeWithConnection(connection -> executeMultiple(connection, initQueries, query));
      } catch (SQLException e) {
        throw new DbException(SimpleMessage.of("Error executing {}", query), e);
      }
    }
  }

  @Override
  @Nonnull
  public <R> CloseableIterator<R> query(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<? extends R> builder) {
    trace("Querying: {}", query);
    try {
      return new JdbcRecordsIterator<>(dataSource, query, builder, rs -> recordReader(converter, rs));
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

    hkConfig.setMaximumPoolSize(config.maxPoolSize());
    hkConfig.setMinimumIdle(config.minIdle());
    hkConfig.setLeakDetectionThreshold(config.leakThreshold().convertTo(DurationUnit.MILLI).longValue());

    configure(hkConfig, config);
    hkConfig.setPoolName(config.name());
    String initSql = config.initSql();
    if (initSql != null) {
      hkConfig.setConnectionInitSql(initSql);
    }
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

  @Override
  public Status check() {
    try {
      var records = list(config.dependencyCheckSql(), r -> r.read(1, ObjectType.OBJECT_TYPE));
      if (records.isEmpty()) {
        return new Status(
            getClass(),
            config.name(),
            false,
            Messages.format("DB returned no records for the test SQL query: {}", config.dependencyCheckSql()),
            null
        );
      }
      return new Status(
          getClass(),
          config.name(),
          true
      );
    } catch (DbException e) {
      return new Status(
          getClass(),
          config.name(),
          false,
          Messages.format("Error executing test SQL: {}", config.dependencyCheckSql()),
          e
      );
    }
  }

  @SuppressWarnings("PMD.EmptyMethodInAbstractClassShouldBeAbstract")
  protected void configure(@Nonnull HikariConfig hkConfig, @Nonnull C dbConfig) {
    // no-op
  }

  protected JdbcRecordReader recordReader(Converter converter, ResultSet resultSet) {
    return new JdbcRecordReader(converter, resultSet);
  }

  /* default */ void configure(@Nullable TracingManager tracingManager, @Nonnull Converter converter) {
    if (tracingManager != null) {
      this.registry = tracingManager.registry();
    }
    this.converter = converter;
  }

  private boolean executeMultiple(Connection connection, Iterable<String> initQueries, SqlQuery query) throws SQLException {
    for (String initQuery : initQueries) {
      trace("Executing: {}", initQuery);
      executeWithStatement(connection, initQuery);
    }
    trace("Executing: {}", query);
    return executeWithStatement(connection, query);
  }

  private <R> R executeWithConnection(SqlFunction<? super Connection, R> operation) throws SQLException {
    try (Connection connection = dataSource.getConnection()) {
      return operation.apply(connection);
    }
  }

  private boolean executeWithStatement(Connection connection, SqlQuery query) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(query.commentedSql())) {
      query.applyParameters(statement);
      return statement.execute();
    }
  }

  private boolean executeWithStatement(Connection connection, String query) {
    try (Statement statement = connection.createStatement()) {
      return statement.execute(query);
    } catch (SQLException e) {
      throw new DbException(SimpleMessage.of("Error executing {}", query), e);
    }
  }

  @FunctionalInterface
  private interface SqlFunction<T, R> {

    R apply(T arg) throws SQLException;

  }

}
