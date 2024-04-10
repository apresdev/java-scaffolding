package dev.apres.scaffolding.db.sql;

import java.sql.SQLException;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.type.ValueType;

/**
 * Reads the result of a SQL query.
 */
public interface SqlRecordReader {

  /**
   * Reads the column with the given name using the provider type.
   */
  <T> T read(@Nonnull String name, @Nonnull ValueType type) throws SQLException;

  /**
   * Reads the column at the given index using the provider type.
   */
  <T> T read(int index, @Nonnull ValueType type) throws SQLException;

  /**
   * Returns the number of columns available in the results.
   */
  int columnCount() throws SQLException;

  /**
   * Returns the names of the columns available to read.
   */
  Iterable<String> columns() throws SQLException;

}
