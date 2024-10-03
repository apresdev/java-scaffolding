package dev.apres.scaffolding.db.sql.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import javax.sql.DataSource;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.SimpleType;

class JdbcRecordsIteratorTest extends BaseTest {

  private static final SqlQuery QUERY = new SqlQuery("sql");

  @Mock
  private DataSource ds;
  @Mock
  private Connection connection;
  @Mock
  private PreparedStatement statement;
  @Mock
  private PreparedStatement badStatement;
  @Mock
  private ResultSet resultSet;
  @Mock
  private Converter converter;

  @BeforeAll
  static void beforeAll() throws Exception {
    Context.get().set(Context.INSTANCE_KEY, "test");
    Context.get().set(Context.VERSION_KEY, "v1");
  }

  @BeforeEach
  void beforeEach() throws Exception {
    when(ds.getConnection()).thenReturn(connection);
    when(connection.prepareStatement("/* instance=test version=v1 */ sql")).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
    Context.get().set(Context.INSTANCE_KEY, "test");
    Context.get().set(Context.VERSION_KEY, "v1");
  }

  @AfterEach
  void afterEach() throws Exception {
    Context.reset();
  }

  @Test
  void testIterator() throws Exception {
    when(resultSet.next()).thenReturn(true, true, true, false);
    when(resultSet.getObject(1)).thenReturn("a", "b", "c");

    Iterator<String> expected = List.of("a", "b", "c").iterator();
    try (
        JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
            ds,
            QUERY,
            rs -> rs.read(1, SimpleType.STRING),
            rs -> new JdbcRecordReader(converter, rs)
        )
    ) {
      while (iterator.hasNext()) {
        Truth.assertThat(iterator.hasNext()).isTrue();
        Truth.assertThat(iterator.next()).isEqualTo(expected.next());
      }
      Assertions.assertThrows(NoSuchElementException.class, iterator::next);
    }
    Truth.assertThat(expected.hasNext()).isFalse();
    verify(resultSet, times(1)).close();
    verify(statement, times(1)).close();
    verify(connection, times(1)).close();
  }

  @Test
  void testIteratorNextException() throws Exception {
    when(resultSet.next()).thenThrow(new SQLException("error"));
    try (
        JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
            ds,
            QUERY,
            rs -> rs.read(1, SimpleType.STRING),
            rs -> new JdbcRecordReader(converter, rs)
        )
    ) {
      Assertions.assertThrows(DbException.class, iterator::hasNext);
    }
    verify(resultSet, times(1)).close();
    verify(statement, times(1)).close();
    verify(connection, times(1)).close();
  }

  @Test
  void testIteratorReadException() throws Exception {
    when(resultSet.next()).thenReturn(true, true, true, false);
    when(resultSet.getObject(1)).thenThrow(new SQLException("error"));
    try (
        JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
            ds,
            QUERY,
            rs -> rs.read(1, SimpleType.STRING),
            rs -> new JdbcRecordReader(converter, rs)
        )
    ) {
      while (iterator.hasNext()) {
        Truth.assertThat(iterator.hasNext()).isTrue();
        Assertions.assertThrows(DbException.class, iterator::next);
      }
      Assertions.assertThrows(NoSuchElementException.class, iterator::next);
    }
    verify(resultSet, times(1)).close();
    verify(statement, times(1)).close();
    verify(connection, times(1)).close();
  }

  @Test
  void testCloseResultSetException() throws Exception {
    when(resultSet.next()).thenReturn(false);
    doThrow(new SQLException("error")).when(resultSet).close();
    JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
        ds,
        QUERY,
        rs -> rs.read(1, SimpleType.STRING),
        rs -> new JdbcRecordReader(converter, rs)
    );
    Truth.assertThat(iterator.hasNext()).isFalse();
    Assertions.assertThrows(DbException.class, iterator::close);
    verify(resultSet, times(1)).close();
    verify(statement, times(1)).close();
    verify(connection, times(1)).close();
  }

  @Test
  void testClosStatementException() throws Exception {
    when(resultSet.next()).thenReturn(false);
    doThrow(new SQLException("error")).when(statement).close();
    JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
        ds,
        QUERY,
        rs -> rs.read(1, SimpleType.STRING),
        rs -> new JdbcRecordReader(converter, rs)
    );
    Truth.assertThat(iterator.hasNext()).isFalse();
    Assertions.assertThrows(DbException.class, iterator::close);
    verify(resultSet, times(1)).close();
    verify(statement, times(1)).close();
    verify(connection, times(1)).close();
  }

  @Test
  void testStatementException() throws Exception {
    when(connection.prepareStatement("/* instance=test version=v1 */ bad")).thenThrow(new SQLException("bad query"));
    try (
        JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
            ds,
            new SqlQuery("bad"),
            rs -> rs.read(1, SimpleType.STRING),
            rs -> new JdbcRecordReader(converter, rs)
        )
    ) {
      Assertions.assertThrows(DbException.class, iterator::hasNext);
    }
    verify(resultSet, never()).close();
    verify(statement, never()).close();
    verify(connection, times(1)).close();
  }

  @Test
  void testQueryException() throws Exception {
    when(connection.prepareStatement("/* instance=test version=v1 */ bad")).thenReturn(badStatement);
    when(badStatement.executeQuery()).thenThrow(new SQLException("bad query"));
    try (
        JdbcRecordsIterator<String> iterator = new JdbcRecordsIterator<>(
            ds,
            new SqlQuery("bad"),
            rs -> rs.read(1, SimpleType.STRING),
            rs -> new JdbcRecordReader(converter, rs)
        )
    ) {
      Assertions.assertThrows(DbException.class, iterator::hasNext);
    }
    verify(resultSet, never()).close();
    verify(badStatement, times(1)).close();
    verify(connection, times(1)).close();
  }

}
