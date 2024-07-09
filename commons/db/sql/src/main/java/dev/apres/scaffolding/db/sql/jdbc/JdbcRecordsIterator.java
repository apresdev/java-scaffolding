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

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.io.CloseableIterator;

/**
 * An iterator over the results of a query, closing the result set, statement and connection when the iterator is closed.
 */
/* default */ class JdbcRecordsIterator<R> implements CloseableIterator<R> {

  private static final Logger LOG = LoggerFactory.getLogger(JdbcRecordsIterator.class);

  private final Connection connection;
  private final PreparedStatement statement;
  private final ResultSet resultSet;
  private final JdbcRecordReader reader;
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
    this.statement = connection.prepareStatement(query.sql());
    query.applyParameters(statement);
    this.resultSet = statement.executeQuery();
    this.reader = reader.apply(resultSet);
    this.builder = builder;
  }

  @Override
  public boolean hasNext() {
    if (!next) {
      try {
        next = resultSet.next();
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
      return builder.build(reader);
    } catch (SQLException e) {
      throw new DbException("Error reading record from result set", e);
    }
  }

  @Override
  public void close() {
    try (Connection connToClose = connection) {
      try (PreparedStatement stmtToClose = statement) {
        try (ResultSet rsToClose = resultSet) {
          LOG.trace("Closing conn={}: (rs={}, stmt={})", connToClose, rsToClose, stmtToClose);
        }
      }
    } catch (SQLException e) {
      throw new DbException("Error closing query resources", e);
    }
  }

}
