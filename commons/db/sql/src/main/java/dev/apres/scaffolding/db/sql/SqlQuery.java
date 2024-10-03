package dev.apres.scaffolding.db.sql;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;
import com.google.re2j.Pattern;

import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.type.ObjectType;
import dev.apres.scaffolding.type.SimpleType;
import dev.apres.scaffolding.type.ValueAndType;

/**
 * Wrapper around a SQL query and its parameters (for a prepared statement).
 */
public record SqlQuery(@Nonnull String sql, @Nonnull List<SqlParameter<?>> parameters) {

  /**
   * Wrapper around a query without parameters.
   */
  public SqlQuery(@Nonnull String sql) {
    this(sql, List.of());
  }

  public SqlQuery(@Nonnull String sql, @Nonnull SqlParameter<?> first, SqlParameter<?>... rest) {
    this(sql, ImmutableList.<SqlParameter<?>>builder().add(first).add(rest).build());
  }

  public void applyParameters(PreparedStatement statement) throws SQLException {
    int index = 1;
    for (SqlParameter<?> parameter : parameters()) {
      parameter.set(statement, index++);
    }
  }

  public String commentedSql() {
    return Messages.format(
        "/* instance={} version={} */ {}",
        Context.get().get(Context.INSTANCE_KEY),
        Context.get().get(Context.VERSION_KEY),
        sql()
    );
  }

  @Override
  public String toString() {
    if (parameters().isEmpty()) {
      return Messages.format("SqlQuery[sql={}]", sql());
    }
    AtomicInteger cnt = new AtomicInteger();
    Resolver resolver = new PatternReplacementResolver(
        Pattern.compile("(\\?)"),
        1,
        -1,
        s -> parameters().size() > cnt.get() ? value(parameters().get(cnt.getAndIncrement())) : "<missing parameter value>"
    );
    String resolved = (String) resolver.resolve(sql());
    return Messages.format(
        """
        SqlQuery[
          parameterized={}
          parameters={}
          resolved={}
        ]
        """,
        sql(),
        parameters(),
        resolved
    );
  }

  private String value(SqlParameter<?> parameter) {
    Object value = parameter.value();
    if (value instanceof Number || value instanceof Boolean) {
      return String.valueOf(value);
    }
    return Messages.format("'{}'", String.valueOf(value));
  }

  @FunctionalInterface
  private interface SetParameter<T> {

    void set(PreparedStatement statement, int index, T value) throws SQLException;

  }

  /**
   * A SQL parameter in a prepared statement.
   */
  public record SqlParameter<T>(@Nullable T value, @Nonnull SetParameter<? super T> set) {

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    /* default */ void set(PreparedStatement statement, int index) throws SQLException {
      set.set(statement, index, value);
    }

    /**
     * Creates a new SQL parameter for a string value.
     */
    @Nonnull
    public static SqlParameter<String> string(@Nullable String value) {
      return new SqlParameter<>(value, PreparedStatement::setString);
    }

    /**
     * Creates a new SQL parameter for a number value.
     */
    @Nonnull
    public static SqlParameter<Object> number(@Nullable Number value) {
      Number number = value;
      if (number instanceof BigInteger bigInteger) {
        number = new BigDecimal(bigInteger);
      }
      return new SqlParameter<>(number, PreparedStatement::setObject);
    }

    /**
     * Creates a new SQL parameter for a boolean value.
     */
    @Nonnull
    public static SqlParameter<Object> bool(@Nullable Boolean value) {
      return new SqlParameter<>(value, PreparedStatement::setObject);
    }

    /**
     * Creates a new SQL parameter for a timestamp value ({@link Timestamp}).
     */
    @Nonnull
    public static SqlParameter<Object> timestamp(@Nullable TemporalAccessor value) {
      return new SqlParameter<>(convert(value), PreparedStatement::setObject);
    }

    /**
     * Creates a new SQL parameter for a time value ({@link Time}).
     */
    @Nonnull
    public static SqlParameter<Object> time(@Nullable TemporalAccessor value) {
      return new SqlParameter<>(convert(value), PreparedStatement::setObject);
    }

    /**
     * Creates a new SQL parameter for a date value ({@link Date}).
     */
    @Nonnull
    public static SqlParameter<Object> date(@Nullable TemporalAccessor value) {
      return new SqlParameter<>(convert(value), PreparedStatement::setObject);
    }

    /**
     * Creates a new SQL parameter for a UUID value ({@link java.util.UUID}).
     */
    @Nonnull
    public static SqlParameter<Object> uuid(@Nullable UUID value) {
      return new SqlParameter<>(value, PreparedStatement::setObject);
    }

    /**
     * Creates a new SQL parameter for a value of unknown type, letting the driver figure it out.
     */
    @Nonnull
    public static SqlParameter<?> object(@Nullable Object value) {
      if (value instanceof TemporalAccessor temporalAccessor) {
        return timestamp(temporalAccessor);
      }
      if (value instanceof Number number) {
        return number(number);
      }
      ValueAndType vt = ValueAndType.inferType(value, SimpleType.NUMBER, ObjectType.OBJECT_TYPE);
      if (vt.type() == SimpleType.NUMBER) {
        return number(vt.type().cast(vt.value()));
      }
      return new SqlParameter<>(value, PreparedStatement::setObject);
    }

    private static Timestamp convert(TemporalAccessor value) {
      if (value == null) {
        return null;
      }
      ZonedDateTime zdt = Dates.convertToZonedDateTime(value);
      return new Timestamp(zdt.toInstant().toEpochMilli());
    }

  }

}
