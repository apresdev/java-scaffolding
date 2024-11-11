package dev.apres.scaffolding.model.validation;

import javax.annotation.Nonnull;

import com.google.common.collect.Lists;

public final class Validators {

  /**
   * Hide the constructor of this utility class.
   */
  private Validators() {
    throw new AssertionError();
  }

  /**
   * Creates a validator that always returns true.
   *
   * @param <T> The model type.
   * @return a validator that always returns true.
   */
  public static <T> Validator<T> alwaysValid() {
    return m -> ValidationResult.success();
  }

  /**
   * Creates a validator that always returns false.
   *
   * @param <T> The model type.
   * @return a validator that always returns false.
   */
  public static <T> Validator<T> alwaysInvalid() {
    return m -> ValidationResult.failure();
  }

  /**
   * Creates a validator that always returns false.
   *
   * @param <T> The model type.
   * @return a validator that always returns false.
   */
  @SafeVarargs
  public static <T> Validator<T> chain(@Nonnull final Validator<T>... delegates) {
    return model -> {
      var failed = false;
      final var errors = Lists.<ValidationError>newArrayList();

      for (final var delegate : delegates) {
        final var result = delegate.validate(model);
        if (!result.status()) {
          failed = true;
          errors.addAll(result.errors());
        }
      }

      if (failed) {
        return ValidationResult.failure(errors);
      }

      return ValidationResult.success();

    };
  }

}
