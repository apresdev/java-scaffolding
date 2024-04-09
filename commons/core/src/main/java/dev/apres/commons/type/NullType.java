package dev.apres.scaffolding.type;

import javax.annotation.Nonnull;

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

}
