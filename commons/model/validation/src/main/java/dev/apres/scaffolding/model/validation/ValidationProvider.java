package dev.apres.scaffolding.model.validation;

import javax.annotation.Nonnull;

/**
 * A validation provider.
 */
public interface ValidationProvider {

  /**
   * Provides a validator for a given target model class.
   *
   * @param target The model class.
   * @param <T> The model type.
   * @return a validator that validates a given model.
   */
  @Nonnull
  <T> Validator<T> provide(@Nonnull Class<T> target);

}
