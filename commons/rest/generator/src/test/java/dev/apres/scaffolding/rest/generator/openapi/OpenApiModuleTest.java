package dev.apres.scaffolding.rest.generator.openapi;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.IOException;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;

class OpenApiModuleTest {

  @Test
  void testProvideFullyResolvedParserConditionsNotMet() throws IOException {
    final var harness = OpenApiModule.provideFullyResolvedParser();
    final var cause = assertThrows(InvalidArgumentException.class, () ->
        harness.parse(File.createTempFile("open-api-test", "spec"))
    );

    Truth.assertThat(cause).hasMessageThat().startsWith("failed to parse specification file");
  }

  @Test
  void testProvideUnresolvedParserConditionsNotMet() {
    final var harness = OpenApiModule.provideUnresolvedParser();
    final var cause = assertThrows(InvalidArgumentException.class, () ->
        harness.parse(File.createTempFile("open-api-test", "spec"))
    );

    Truth.assertThat(cause).hasMessageThat().startsWith("failed to parse specification file");
  }

}
