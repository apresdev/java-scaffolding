package dev.apres.scaffolding.model.validation;

import static dev.apres.scaffolding.model.validation.ValidationResultSubject.validationResults;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

class ValidationResultTest {

  @Test
  void testSuccess() {
    Truth.assertAbout(validationResults()).that(ValidationResult.success()).isSuccess();
  }

  @Test
  void testFailure() {
    Truth.assertAbout(validationResults()).that(ValidationResult.failure()).isFailure();
  }

  @Test
  void testFailureWithErrorStrings() {
    Truth.assertAbout(validationResults())
        .that(ValidationResult.failure("1", "2"))
        .hasErrorsThat()
        .containsExactly(
            ValidationError.from("1"),
            ValidationError.from("2")
        );
  }

  @Test
  void testFailureWithErrors() {
    Truth.assertAbout(validationResults())
        .that(
            ValidationResult.failure(
                ValidationError.from("id", "is required"),
                ValidationError.from("name", "must not be empty")
            )
        )
        .hasErrorsThat()
        .containsExactly(
            ValidationError.from("id", "is required"),
            ValidationError.from("name", "must not be empty")
        );
  }

}
