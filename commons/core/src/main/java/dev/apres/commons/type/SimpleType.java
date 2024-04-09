package dev.apres.scaffolding.type;

import java.time.temporal.TemporalAccessor;
import java.util.Optional;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.util.Maths;

/**
 * Enum for simple Java types.
 */
@SuppressWarnings("unchecked")
public enum SimpleType implements ValueType {

  BOOLEAN(Boolean.class) {
    @Nonnull
    @Override
    public <T> Optional<T> parse(@Nonnull String value) {
      if (Boolean.TRUE.toString().equalsIgnoreCase(value)) {
        return Optional.of((T) Boolean.TRUE);
      }
      if (Boolean.FALSE.toString().equalsIgnoreCase(value)) {
        return Optional.of((T) Boolean.FALSE);
      }
      return Optional.empty();
    }

    @Nonnull
    @Override
    public <T> Optional<T> convert(@Nonnull Object value) {
      if (value instanceof Number number) {
        return (Optional<T>) Optional.of(Maths.compare(number, 0) != 0);
      }
      return Optional.empty();
    }
  },
  NUMBER(Number.class) {
    @Nonnull
    @Override
    public <T> Optional<T> parse(@Nonnull String value) {
      return NumberType.BIG_DECIMAL.parse(value);
    }

    @Nonnull
    @Override
    public <T> Optional<T> convert(@Nonnull Object value) {
      return NumberType.BIG_DECIMAL.convert(value);
    }
  },
  DATE_TIME(TemporalAccessor.class) {
    @Nonnull
    @Override
    public <T> Optional<T> parse(@Nonnull String value) {
      return DateType.ZONED_DATE_TIME.parse(value);
    }

    @Nonnull
    @Override
    public <T> Optional<T> convert(@Nonnull Object value) {
      return DateType.ZONED_DATE_TIME.convert(value);
    }
  },
  STRING(String.class) {
    @Nonnull
    @Override
    public <T> Optional<T> parse(@Nonnull String value) {
      return Optional.of((T) value);
    }

    @Nonnull
    @Override
    public <T> Optional<T> convert(@Nonnull Object value) {
      return Optional.of((T) String.valueOf(value));
    }
  },
  BINARY(byte[].class) {
    @Nonnull
    @Override
    public <T> Optional<T> parse(@Nonnull String value) {
      return Optional.of((T) value.getBytes(Defaults.DEFAULT_CHARSET));
    }
  },
  UUID(java.util.UUID.class) {
    @Nonnull
    @Override
    @SuppressWarnings("PMD.EmptyCatchBlock")
    public <T> Optional<T> parse(@Nonnull String value) {
      try {
        return Optional.of((T) java.util.UUID.fromString(value));
      } catch (IllegalArgumentException e) {
        // ignore
      }
      return Optional.empty();
    }
  };

  private final Class<?> javaType;

  SimpleType(Class<?> javaType) {
    this.javaType = javaType;
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return javaType;
  }
}
