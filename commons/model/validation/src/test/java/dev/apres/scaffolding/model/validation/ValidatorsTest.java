package dev.apres.scaffolding.model.validation;

import static dev.apres.scaffolding.model.validation.ValidationResultSubject.validationResults;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class ValidatorsTest extends BaseTest implements TestUtilities {

  @Test
  void testAlwaysValid() {
    final var validator = Validators.alwaysValid();
    Truth.assertThat(validator.validate("test").status()).isTrue();
  }

  @Test
  void testAlwaysInvalid() {
    final var validator = Validators.alwaysInvalid();
    Truth.assertThat(validator.validate("test").status()).isFalse();
  }

  @Test
  void testChain() {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Create three validators.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final Validator<String> startsWithFoo =
        (String s) -> s.startsWith("foo")
                      ? ValidationResult.success()
                      : ValidationResult.failure("must start with foo");

    final Validator<String> containsBar =
        (String s) -> s.contains("Bar")
                      ? ValidationResult.success()
                      : ValidationResult.failure("must contain Bar");

    final Validator<String> endsWithBaz =
        (String s) -> s.endsWith("Baz")
                      ? ValidationResult.success()
                      : ValidationResult.failure("must end with Baz");

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Create the chained validator.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var validator = Validators.chain(startsWithFoo, containsBar, endsWithBaz);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure passes if all validators are successful.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Truth.assertAbout(validationResults()).that(validator.validate("fooBarBaz")).isSuccess();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Ensure fails if at least one validator fails
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Truth.assertAbout(validationResults())
        .that(validator.validate("booBarBaz"))
        .hasErrorsThat()
        .containsExactly(ValidationError.from("must start with foo"));

    Truth.assertAbout(validationResults())
        .that(validator.validate("fooFarBaz"))
        .hasErrorsThat()
        .containsExactly(ValidationError.from("must contain Bar"));

    Truth.assertAbout(validationResults())
        .that(validator.validate("fooBarFaz"))
        .hasErrorsThat()
        .containsExactly(ValidationError.from("must end with Baz"));

    Truth.assertAbout(validationResults())
        .that(validator.validate("should fail all"))
        .hasErrorsThat()
        .containsExactly(
            ValidationError.from("must start with foo"),
            ValidationError.from("must contain Bar"),
            ValidationError.from("must end with Baz")
        );

  }

}
