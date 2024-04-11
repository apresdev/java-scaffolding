package dev.apres.scaffolding.type;

import java.util.EnumSet;
import java.util.Optional;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/**
 * {@link ValueType} for any {@link Enum}.
 */
@SuppressWarnings("unchecked")
public record EnumType<E extends Enum<E>>(@Nonnull Class<E> enumType) implements ValueType {

  /* default */ static final ValueType ENUM_TYPE = new EnumType<>(Enum.class);

  @Nonnull
  @Override
  public String name() {
    return enumType.getName();
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return enumType;
  }

  @Nonnull
  @Override
  public ValueType rawType(@Nonnull Object value, @Nonnull Iterable<? extends ValueType> candidates) {
    Class<?> type = value.getClass();
    Check.that(Enum.class.isAssignableFrom(type))
        .otherwise(() -> SimpleMessage.of("Can't create EnumType for {}", value), TypeException::new);
    if (!type.isEnum()) {
      // enum value defining its own methods, refer to the actual enum type, which is the super class
      type = type.getSuperclass();
    }
    return new EnumType<>((Class<Enum>) type);
  }

  @Nonnull
  @Override
  public <T> Optional<T> parse(@Nonnull String value) {
    if (enumType.isEnum()) {
      for (E enumValue : EnumSet.allOf(enumType)) {
        if (enumValue.toString().equalsIgnoreCase(value)) {
          return Optional.of((T) enumValue);
        }
      }
    }
    return Optional.empty();
  }

}
