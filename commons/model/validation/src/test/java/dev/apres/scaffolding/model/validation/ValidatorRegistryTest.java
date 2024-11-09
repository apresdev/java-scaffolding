package dev.apres.scaffolding.model.validation;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class ValidatorRegistryTest extends BaseTest {

  @Test
  void testConstructorNull() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ValidatorRegistry(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("validators must not be null");
  }

  @Test
  void testProvideNull() {
    // This should fail
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ValidatorRegistry(Map.of()).provide(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("modelClass must not be null");
  }

  @Test
  void testProvide() {
    final var registry = new ValidatorRegistry(
        Map.of(
            String.class, (String s) -> _ValidationResult.builder().status(!s.isEmpty()).build(),
            Integer.class, Validators.alwaysInvalid()
        )
    );

    // This should fail
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> registry.provide(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("modelClass must not be null");

    // This should validate that the string is not empty.
    final var stringValidator = registry.provide(String.class);
    Truth.assertThat(stringValidator.validate("").status()).isFalse();
    Truth.assertThat(stringValidator.validate("test").status()).isTrue();

    // This should be alwaysInvalid()
    final var integerValidator = registry.provide(Integer.class);
    Truth.assertThat(integerValidator.validate(-1).status()).isFalse();
    Truth.assertThat(integerValidator.validate(0).status()).isFalse();
    Truth.assertThat(integerValidator.validate(1).status()).isFalse();

    // This should default to alwaysValid()
    final var booleanValidator = registry.provide(Boolean.class);
    Truth.assertThat(booleanValidator.validate(true).status()).isTrue();
    Truth.assertThat(booleanValidator.validate(false).status()).isTrue();

  }

}
