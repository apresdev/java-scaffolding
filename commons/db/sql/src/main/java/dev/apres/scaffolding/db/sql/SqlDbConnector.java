package dev.apres.scaffolding.db.sql;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;

import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.io.CloseableIterator;
import dev.apres.scaffolding.lifecycle.Dependency;
import dev.apres.scaffolding.lifecycle.Terminable;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.type.NumberType;

/**
 * A connector to access data in a SQL database.
 */
public interface SqlDbConnector extends Terminable, Dependency {

  /**
   * Executes the given query.
   */
  void execute(@Nonnull SqlQuery query);

  /**
   * Executes the given query, running first the {@code initQueries} using the same connection.
   *
   * <p>This can be used for instance to switch database with {@code USE <db>}.
   */
  void execute(@Nonnull SqlQuery query, @Nonnull Iterable<String> initQueries);

  /**
   * Executes the given query, using the provided {@link SqlRecordBuilder} to build a record for each record in the results.
   */
  <R> CloseableIterator<R> query(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<? extends R> builder);

  /**
   * Executes the given query.
   */
  default void execute(@Nonnull String sql) {
    execute(new SqlQuery(sql));
  }

  /**
   * Executes the given query, using the provided {@link SqlRecordBuilder} to build a record for each record in the results.
   */
  default <R> CloseableIterator<R> query(@Nonnull String sql, @Nonnull SqlRecordBuilder<? extends R> builder) {
    return query(new SqlQuery(sql), builder);
  }

  /**
   * Executes the given query, using the provided {@link SqlRecordBuilder} to build a record for each record in the results, that are then fed to the
   * provided {@link Consumer}.
   */
  default <R> void query(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<R> builder, @Nonnull Consumer<? super R> consumer) {
    try (CloseableIterator<R> records = query(query, builder)) {
      while (records.hasNext()) {
        consumer.accept(records.next());
      }
    }
  }

  /**
   * Executes the given query, using the provided {@link SqlRecordBuilder} to build a record for each record in the results, that are then fed to the
   * provided {@link Consumer}.
   */
  default <R> void query(@Nonnull String sql, @Nonnull SqlRecordBuilder<R> builder, @Nonnull Consumer<? super R> consumer) {
    query(new SqlQuery(sql), builder, consumer);
  }

  /**
   * Lists the records matching the provided query.
   */
  default <R> List<R> list(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<? extends R> builder) {
    List<R> list = Lists.newArrayList();
    query(query, builder, list::add);
    return Collections.unmodifiableList(list);
  }

  /**
   * Lists the records matching the provided query.
   */
  default <R> List<R> list(@Nonnull String sql, @Nonnull SqlRecordBuilder<? extends R> builder) {
    return list(new SqlQuery(sql), builder);
  }

  /**
   * Counts the number of records in the given table.
   */
  @Nonnull
  default Long count(@Nonnull String table) {
    return get(new SqlQuery(Messages.format("SELECT count(*) FROM {}", table)), reader -> reader.read(1, NumberType.LONG));
  }

  /**
   * Counts the number of records matching the provided query.
   */
  @Nonnull
  default Long count(@Nonnull SqlQuery query) {
    return get(query, reader -> reader.read(1, NumberType.LONG));
  }

  /**
   * Gets a single record using the provided query.
   *
   * <p>If the results contain no or more than one result, an exception is thrown.
   */
  @Nonnull
  default <R> R get(@Nonnull String query, @Nonnull SqlRecordBuilder<? extends R> builder) {
    return get(new SqlQuery(query), builder);
  }

  /**
   * Gets a single record using the provided query.
   *
   * <p>If the results contain no or more than one result, an exception is thrown.
   */
  @Nonnull
  @SuppressWarnings("PMD.PrematureDeclaration")
  // hack to tell Jacoco to ignore the coverage of the method, it complains about a missing branch in the compiler-generated catch block
  // Jacoco only ignores if 'Generated' is in the name of the annotation
  @IgnoreCoverageGenerated
  default <R> R get(@Nonnull SqlQuery query, @Nonnull SqlRecordBuilder<? extends R> builder) {
    try (CloseableIterator<R> iterator = query(query, builder)) {
      if (iterator.hasNext()) {
        R record = iterator.next();
        if (iterator.hasNext()) {
          throw new DbException(SimpleMessage.of("Multiple records found for query {}", query));
        }
        return record;
      }
    }
    throw new DbException(SimpleMessage.of("No records found for query {}", query));
  }

  @Retention(RetentionPolicy.CLASS)
  @interface IgnoreCoverageGenerated {}

}
