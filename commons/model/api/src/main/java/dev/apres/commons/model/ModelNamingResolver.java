package dev.apres.scaffolding.model;

import java.util.Optional;
import javax.annotation.Nonnull;

/**
 * Provides helpers to work with generated model objects.
 */
public interface ModelNamingResolver {

  /**
   * Checks if a type is a model object.
   *
   * @param type the type to check
   * @return {@code true} if it is a model object, {@code false} otherwise
   */
  boolean canBeModelType(@Nonnull Class<?> type);

  /**
   * Provides the implementation class for a base model object class.
   *
   * @param baseClass the base model class
   * @return the implementation, or {@link Optional#empty()} if the implementation is not a model object
   */
  @Nonnull
  Optional<Class<?>> modelImplementation(@Nonnull Class<?> baseClass);

  /**
   * Provides the base model object class for a given implementation.
   *
   * @param implementation the implementation class
   * @return the base class, or {@link Optional#empty()} if the implementation is not a model object
   */
  @Nonnull
  Optional<Class<?>> modelBaseClass(@Nonnull Class<?> implementation);

}
