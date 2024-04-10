package dev.apres.scaffolding.type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javax.annotation.Nonnull;

import com.google.re2j.Pattern;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.util.Maths;

/**
 * {@link ValueType} for any number type.
 */
public enum NumberType implements ValueType {

  SHORT(Short.class, Number::shortValue, Short::valueOf),
  INT(Integer.class, Number::intValue, Integer::valueOf),
  LONG(Long.class, Number::longValue, Long::valueOf),
  BIG_INTEGER(BigInteger.class, num -> Maths.toBigDecimal(num).toBigInteger(), BigInteger::new),
  FLOAT(Float.class, Number::floatValue, Float::valueOf),
  DOUBLE(Double.class, Number::doubleValue, Double::valueOf),
  BIG_DECIMAL(BigDecimal.class, Maths::toBigDecimal, BigDecimal::new);

  private static final Pattern COMMA = Pattern.compile(",");

  private final Class<?> javaType;
  private final UnaryOperator<? super Number> cast;
  private final Function<? super String, ? extends Number> parser;

  NumberType(Class<?> javaType, UnaryOperator<? super Number> cast, Function<? super String, ? extends Number> parser) {
    this.javaType = javaType;
    this.cast = cast;
    this.parser = parser;
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return javaType;
  }

  @Override
  @SuppressWarnings({ "unchecked", "PMD.EmptyCatchBlock" })
  public <T> Optional<T> parse(@Nonnull String value) {
    try {
      Number parsed = parser.apply(COMMA.matcher(value).replaceAll(""));
      if (!isInfinity(parsed)) {
        return Optional.of((T) parsed);
      }
    } catch (NumberFormatException e) {
      // ignore
    }
    return Optional.empty();
  }

  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> convert(@Nonnull Object value) {
    if (value instanceof Number number) {
      return Optional.of((T) cast.apply(number));
    }
    if (value instanceof ZonedDateTime date) {
      return (Optional<T>) Optional.of(Dates.INSTANCE.toEpochMs(date));
    }
    return Optional.empty();
  }

  private boolean isInfinity(Number number) {
    if (number instanceof Float real
        && (real == Float.POSITIVE_INFINITY || real == Float.NEGATIVE_INFINITY)) {
      return true;
    }
    return number instanceof Double real
           && (real == Double.POSITIVE_INFINITY || real == Double.NEGATIVE_INFINITY);
  }

}
