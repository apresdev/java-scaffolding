package dev.apres.commons.db.sql.jdbc;

import java.util.Optional;
import javax.annotation.Nonnull;

import dev.apres.commons.type.ObjectType;
import dev.apres.commons.type.StructType;
import dev.apres.commons.type.ValueType;

public record StructAsObject(StructType struct, ObjectType object) implements ValueType {

  @Nonnull
  @Override
  public String name() {
    return object.name();
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return object.javaType();
  }

  @Nonnull
  @Override
  public ValueType rawType(@Nonnull Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    return object.rawType(value, candidates);
  }

  @Nonnull
  @Override
  public <T> Optional<T> convert(@Nonnull Object value) {
    return object.convert(value);
  }

}
