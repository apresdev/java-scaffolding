package dev.apres.scaffolding.type;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.util.Loop;

/**
 * {@link ValueType} representing a generic parameterized type.
 *
 * @param rawType the raw parameterized type
 * @param arguments the types of the arguments
 */
public record ParameterizedObjectType(@Nonnull Class<?> rawType, @Nonnull List<ValueType> arguments) implements ParameterizedValueType {

  @Nonnull
  @Override
  public ParameterizedValueType forArguments(@Nonnull List<ValueType> arguments) {
    return new ParameterizedObjectType(rawType, arguments);
  }

  @Nonnull
  @Override
  public String name() {
    var names = Loop.map(arguments, ValueType::name);
    return Messages.format("{}<{}>", rawType.getName(), Joiner.on(", ").join(names));
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return rawType;
  }

}
