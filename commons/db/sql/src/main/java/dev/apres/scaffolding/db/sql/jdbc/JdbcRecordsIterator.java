package dev.apres.scaffolding.db.sql.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.function.Function;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.io.CloseableIterator;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * An iterator over the results of a query, closing the result set, statement and connection when the iterator is closed.
 */
/* default */ class JdbcRecordsIterator<R> implements CloseableIterator<R> {

  private static final Logger LOG = LoggerFactory.getLogger(JdbcRecordsIterator.class);

  private final Connection connection;
  private final LazyReference<PreparedStatement> statement;
  private final LazyReference<ResultSet> resultSet;
  private final LazyReference<JdbcRecordReader> reader;
  private final SqlRecordBuilder<? extends R> builder;
  private boolean next;

  /* default */ JdbcRecordsIterator(
      DataSource ds,
      SqlQuery query,
      SqlRecordBuilder<? extends R> builder,
      Function<ResultSet, JdbcRecordReader> reader
  ) throws SQLException {
    super();
    this.connection = ds.getConnection();
    LOG.trace("Acquired {}", connection);
    this.statement = LazyReference.reference(() -> prepareStatement(query));
    this.resultSet = LazyReference.reference(() -> executeQuery(query));
    this.reader = LazyReference.reference(() -> reader.apply(resultSet.get()));
    this.builder = builder;
  }

  @Override
  public boolean hasNext() {
    if (!next) {
      try {
        next = resultSet.get().next();
      } catch (SQLException e) {
        next = false;
        throw new DbException("Error checking for next result in the result set", e);
      }
    }
    return next;
  }

  @Override
  public R next() {
    if (!next) {
      throw new NoSuchElementException("No more results to read");
    }
    try {
      next = false;
      return builder.build(reader.get());
    } catch (SQLException e) {
      throw new DbException("Error reading record from result set", e);
    }
  }

  @Override
  public void close() {
    try (Connection connToClose = connection) {
      closeStatement();
      LOG.trace("Closing conn={}", connToClose);
    } catch (SQLException e) {
      throw new DbException("Error closing query resources", e);
    }
  }

  private PreparedStatement prepareStatement(SqlQuery query) {
    try {
      PreparedStatement stmt = connection.prepareStatement(query.commentedSql());
      query.applyParameters(stmt);
      return stmt;
    } catch (SQLException e) {
      throw new DbException(SimpleMessage.of("Error preparing statement for {}", query), e);
    }
  }

  private void closeStatement() throws SQLException {
    if (statement.computed()) {
      try (PreparedStatement stmtToClose = statement.get()) {
        closeResultSet();
        LOG.trace("Closing stmt={}", stmtToClose);
      }
    }
  }

  private ResultSet executeQuery(SqlQuery query) {
    try {
      return statement.get().executeQuery();
    } catch (SQLException e) {
      throw new DbException(SimpleMessage.of("Error running query {}", query), e);
    }
  }

  private void closeResultSet() throws SQLException {
    if (resultSet.computed()) {
      try (ResultSet rsToClose = resultSet.get()) {
        LOG.trace("Closing result set={})", rsToClose);
      }
    }
  }

}
