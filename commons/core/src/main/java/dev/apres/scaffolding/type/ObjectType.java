package dev.apres.scaffolding.type;

import java.util.Optional;
import javax.annotation.Nonnull;

/**
 * {@link ValueType} for any Java type.
 */
public record ObjectType(@Nonnull Class<?> type) implements ValueType {

  public static final ValueType OBJECT_TYPE = new ObjectType(Object.class);

  @Nonnull
  @Override
  public String name() {
    return type.getName();
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return type;
  }

  @Nonnull
  @Override
  public ValueType rawType(@Nonnull Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    return new ObjectType(value instanceof Class<?> clazz ? clazz : value.getClass());
  }

  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> convert(@Nonnull Object value) {
    return Optional.of((T) value);
  }

  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> parse(@Nonnull String value) {
    return Optional.of((T) value);
  }

}
