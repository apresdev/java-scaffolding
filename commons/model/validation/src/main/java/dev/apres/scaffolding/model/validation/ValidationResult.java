package dev.apres.scaffolding.model.validation;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.Loop;

@Model
public interface ValidationResult {

  /**
   * The validation status.  true implies success, false implies failure.
   *
   * @return The validation status.
   */
  boolean status();

  /**
   * The collection of errors that occurred.
   *
   * @return The collection of errors that occurred.
   */
  @Nonnull
  List<ValidationError> errors();

  /**
   * Creates a successful validation result.
   *
   * @return the success result.
   */
  static ValidationResult success() {
    return _ValidationResult.builder().status(true).build();
  }

  /**
   * Creates a failed validation result.
   *
   * @return the failed result.
   */
  static ValidationResult failure() {
    return ValidationResult.failure(List.of());
  }

  /**
   * Creates a failed validation result.
   *
   * @param errors the collection of errors.
   * @return the failed result.
   */
  static ValidationResult failure(@Nonnull final String... errors) {
    return ValidationResult.failure(Loop.map(List.of(errors), ValidationError::from));
  }

  /**
   * Creates a failed validation result.
   *
   * @param errors the collection of errors.
   * @return the failed result.
   */
  static ValidationResult failure(@Nonnull final ValidationError... errors) {
    return ValidationResult.failure(List.of(errors));
  }

  /**
   * Creates a failed validation result.
   *
   * @param errors the collection of errors.
   * @return the failed result.
   */
  static ValidationResult failure(@Nonnull final Iterable<ValidationError> errors) {
    return
        _ValidationResult.builder()
            .status(false)
            .errors(errors)
            .build();
  }

}
