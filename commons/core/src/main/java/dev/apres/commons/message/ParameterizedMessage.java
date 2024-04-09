package dev.apres.scaffolding.message;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.util.Loop;

/**
 * A message that can be parameterized given a pattern.
 */
public interface ParameterizedMessage extends Message {

  /**
   * The pattern of the message with placeholders for parameters.
   *
   * @return the message pattern
   */
  @Nonnull
  String pattern();

  /**
   * The message parameters.
   *
   * <p>The parameters may be one of:
   * <ul>
   *   <li>a primitive or any java object where {@link Object#toString()} will be use to replace in the message pattern</li>
   *   <li>a {@link java.util.function.Supplier} where {@link Supplier#get()} will be invoked before replacing in the message pattern</li>
   *   <li>an {@link java.util.Optional} where {@link Optional#get()} will be invoked before replacing in the message pattern if a value is
   *   present, {@code null} otherwise</li>
   *   <li>a {@link Message} where {@link Message#message()} will be invoked before replacing in the message pattern</li>
   *   <li>a {@link Throwable} where the message and stack trace will be used for replacing in the message pattern, if it is the last parameter</li>
   * </ul>
   *
   * @return the message parameters
   */
  @Nonnull
  List<Object> parameters();

  /**
   * The list of resolved parameters ready to replace the placeholders in the message patterns.
   *
   * @return the resolved parameters
   * @see Messages#resolve(Object)
   */
  @Nonnull
  default List<Object> resolvedParameters() {
    return Loop.map(parameters(), Messages::resolve);
  }

  /**
   * The resolved message with placeholders replaced with actual parameter values.
   *
   * @return the message
   */
  @Override
  @Nonnull
  default String message() {
    return Messages.format(pattern(), parameters());
  }

}
