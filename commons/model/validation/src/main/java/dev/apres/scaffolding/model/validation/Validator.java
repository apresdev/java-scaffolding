package dev.apres.scaffolding.model.validation;

import javax.annotation.Nonnull;

/**
 * The base interface for a model validator.
 *
 * @param <T> The model type.
 */
public interface Validator<T> {

  /**
   * Validates a model.
   *
   * @param model The model to be validated.
   * @return the validation result
   */
  @Nonnull
  ValidationResult validate(@Nonnull T model);

}
