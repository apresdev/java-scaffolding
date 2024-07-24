package dev.apres.scaffolding.rest.generator.openapi;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;

import com.google.common.truth.Truth;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.test.BaseTest;

class OpenApiProviderParserTest extends BaseTest {

  @Mock
  OpenApiParser openApiParser;

  @Mock
  OpenAPI specification;

  @BeforeEach
  void setUp() {
    doReturn(specification).when(openApiParser).parse(any(File.class));
  }

  @Test
  void testConfigureFile() {
    final var harness = new OpenApiProviderParser(openApiParser);
    harness.configure(mock(File.class));

    final var output = harness.get();

    Truth.assertThat(output).isSameInstanceAs(specification);

  }

  @Test
  void testConfigure() {
    final var harness = new OpenApiProviderParser(openApiParser);
    harness.configure(specification);

    final var output = harness.get();

    Truth.assertThat(output).isSameInstanceAs(specification);
  }

  @Test
  void testGetUnconfigured() {
    final var harness = new OpenApiProviderParser(openApiParser);
    final var cause = assertThrows(IllegalStateException.class, harness::get);

    Truth.assertThat(cause).hasMessageThat().isEqualTo("OpenApiProviderParser has not been configured.");
  }

}
