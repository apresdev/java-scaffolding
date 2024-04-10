package dev.apres.scaffolding.db.sql;

import java.sql.SQLException;
import javax.annotation.Nonnull;

/**
 * Interface to build a Java object from a database record.
 */
@FunctionalInterface
public interface SqlRecordBuilder<R> {

  /**
   * Builds a Java record out of the provided {@link SqlRecordReader} pointed at a given record from the database results.
   */
  @Nonnull
  R build(@Nonnull SqlRecordReader reader) throws SQLException;

}
