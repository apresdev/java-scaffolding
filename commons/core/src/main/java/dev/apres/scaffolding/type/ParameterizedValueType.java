package dev.apres.scaffolding.type;

import java.util.List;
import javax.annotation.Nonnull;

public interface ParameterizedValueType extends ValueType {

  /**
   * The type of the arguments.
   */
  @Nonnull
  List<ValueType> arguments();

  /**
   * Builds a parameterized type with the provided arguments.
   */
  @Nonnull
  ParameterizedValueType forArguments(@Nonnull List<ValueType> arguments);

}
