package dev.apres.scaffolding.type;

import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.Null;

/**
 * Represents the type of a value inferred at runtime.
 */
public interface ValueType {

  /**
   * The name of the type.
   */
  @Nonnull
  String name();

  /**
   * The Java type it represents.
   */
  @Nonnull
  Class<?> javaType();

  /**
   * If the type representation depends on the actual value, provides the specific instance of this type for the given value.
   *
   * @param value the value that can be represented using this type
   * @param candidates the list of possible types used to infer the type of the value
   * @return the value-specific instance of this type, or {@code this} if the type is not value-specific
   */
  @Nonnull
  default ValueType rawType(@Nonnull Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    return this;
  }

  /**
   * Casts the provided value into this type.
   */
  @Nullable
  @SuppressWarnings("unchecked")
  default <T> T cast(@Nullable Object value) {
    if (Null.isNull(value)) {
      return null;
    }
    if (isAssignableFrom(value.getClass())) {
      return (T) value;
    }
    if (value instanceof String string) {
      Optional<T> parsed = parse(string);
      if (parsed.isPresent()) {
        return parsed.get();
      }
    }
    return (T) convert(value).orElseThrow(ValueAndType.typeCastException(value, this));
  }

  /**
   * Checks if a given Java class can be represented using this type.
   */
  default boolean isAssignableFrom(@Nonnull Class<?> type) {
    return javaType().isAssignableFrom(type);
  }

  /**
   * Tries to parse the provided string into a value of this type.
   */
  @Nonnull
  default <T> Optional<T> parse(@Nonnull String value) {
    return Optional.empty();
  }

  /**
   * Tries to convert the provided value into a value of this type.
   */
  @Nonnull
  default <T> Optional<T> convert(@Nonnull Object value) {
    return Optional.empty();
  }

}
