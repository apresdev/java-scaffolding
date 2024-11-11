package dev.apres.scaffolding.db;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.validation.ValidationError;
import dev.apres.scaffolding.test.BaseTest;

class InvalidItemExceptionTest extends BaseTest {

  @Test
  void testInvalidItemException() {

    final var input = List.of(
        ValidationError.from("foo"),
        ValidationError.from("bar")
    );

    final var cause = new InvalidItemException(String.class, input);
    Truth.assertThat(cause).hasMessageThat().isEqualTo("invalid String");
    Truth.assertThat(cause.validationErrors()).containsExactlyElementsIn(input);

  }

}
