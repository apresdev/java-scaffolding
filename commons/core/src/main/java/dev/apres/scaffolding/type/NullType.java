package dev.apres.scaffolding.type;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.Null;

/**
 * Marker for a null value, whose type cannot be inferred.
 */
public record NullType() implements ValueType {

  public static final NullType INSTANCE = new NullType();

  @Nonnull
  @Override
  public String name() {
    return Null.INSTANCE.toString();
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return Null.class;
  }

  @SuppressWarnings("unchecked")
  @Nullable
  @Override
  public <T> T cast(@Nullable Object value) {
    if (Null.isNull(value)) {
      return (T) Null.INSTANCE;
    }
    throw ValueAndType.typeCastException(value, this).get();
  }

}
