package dev.apres.scaffolding.db.sql;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;

import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.util.Loop;

/**
 * Utility to build a SQL insert query for multiple records.
 */
@SuppressWarnings("PMD.AvoidStringBufferField")
public class SqlInsertQuery {

  private static final int SB_LENGTH = 1024;
  private static final String PLACEHOLDER = "?";
  private static final char SEPARATOR = ',';
  private static final Joiner JOINER = Joiner.on(SEPARATOR);

  private final String prefix;
  private final StringBuilder insert;
  private final List<SqlParameter<?>> parameters = Lists.newArrayList();
  private int rows;

  /**
   * Creates a new query to insert values into the given table.
   *
   * <p>Note that the name of the table should already be properly escaped or quoted. For instance if the table name has a space, the table name
   * provided here should already be quoted: {@code new SqlInsertQuery("\"my table\"")} rather than {@code new SqlInsertQuery("my table")}.
   */
  public SqlInsertQuery(String table) {
    super();
    this.prefix = Messages.format("INSERT INTO {} VALUES ", table);
    this.insert = new StringBuilder(SB_LENGTH).append(prefix);
  }

  /**
   * Creates a new query to insert values into the given table.
   *
   * <p>Note that the name of the schema/table should already be properly escaped or quoted.
   *
   * @see SqlInsertQuery#SqlInsertQuery(String)  SqlInsertQuery
   */
  public SqlInsertQuery(String schema, String table) {
    this(Messages.format("{}.{}", schema, table));
  }

  /**
   * Adds a new record.
   */
  public void add(SqlParameter<?>... columns) {
    add(Arrays.asList(columns));
  }

  public void add(Collection<SqlParameter<?>> columns) {
    if (rows > 0) {
      insert.append(SEPARATOR);
    }
    appendRow(columns);
    rows++;
  }

  /**
   * Creates the SQL query to execute against the connector.
   */
  public SqlQuery query() {
    List<SqlParameter<?>> copy = List.copyOf(parameters);
    String query = insert.toString();
    reset();
    return new SqlQuery(query, copy);
  }

  private void appendRow(Collection<SqlParameter<?>> columns) {
    parameters.addAll(columns);
    List<String> placeholders = Loop.map(columns, column -> PLACEHOLDER);
    insert.append(Messages.format("({})", JOINER.join(placeholders)));
  }

  private void reset() {
    parameters.clear();
    insert.setLength(0);
    insert.append(prefix);
    rows = 0;
  }

}
