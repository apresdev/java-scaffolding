package io.lavyzon.commons.serde.polymorphism;

import javax.annotation.Nonnull;

import org.immutables.value.Value;
import org.immutables.value.Value.Immutable;

import io.lavyzon.commons.immutable.ModelStyle;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.util.Check;

/**
 * Binds an implementation type to a contract (an interface) and a serialization type identifier, so that the right implementation can be discovered
 * when deserializing the object.
 */
@Immutable
@ModelStyle
public interface PolymorphicBinding {

  /**
   * The serialization type identifier.
   */
  @Nonnull
  String typeIdentifier();

  /**
   * The contract (interface) this binding is for.
   */
  @Nonnull
  Class<?> contract();

  /**
   * The implementation type to use when deserializing and object with the type identifier defined in this binding.
   */
  @Nonnull
  Class<?> implementation();

  @Value.Check
  default void validate() {
    Check.that(contract().isAssignableFrom(implementation()))
        .otherwise(() -> SimpleMessage.of("{} is not an implementation of {}", implementation(), contract()));
  }

  @Nonnull
  static PolymorphicBinding of(@Nonnull String typeIdentifier, @Nonnull Class<?> contract, @Nonnull Class<?> implementation) {
    return _PolymorphicBinding
        .builder()
        .typeIdentifier(typeIdentifier)
        .contract(contract)
        .implementation(implementation)
        .build();
  }

}
