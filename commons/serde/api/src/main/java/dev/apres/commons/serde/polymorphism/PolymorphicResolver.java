package dev.apres.scaffolding.serde.polymorphism;

import java.util.Optional;
import javax.annotation.Nonnull;

/**
 * Provides the mapping between an implementation and its serialization type identifier for polymorphic (de)serialization.
 */
public interface PolymorphicResolver {

  /**
   * Provides the type identifier to use for the given implementation type.
   *
   * @param implementation the implementation type
   * @return the type identifier or {@link Optional#empty()} if the type identifier is not defined for the implementation
   */
  @Nonnull
  Optional<String> typeIdentifier(@Nonnull Class<?> implementation);

  /**
   * Provides the implementation type to use for the given contract and type identifier name.
   *
   * @param contract the contract to implement
   * @param name the type identifier
   * @return the implementation or {@link Optional#empty()} is the type identifier is not known for this contract
   */
  @Nonnull
  Optional<Class<?>> implementation(@Nonnull Class<?> contract, @Nonnull String name);

}
