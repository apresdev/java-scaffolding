package dev.apres.scaffolding.rest.generator.test;

import static org.mockito.Mockito.mock;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

class OpenApiTestProcessorTest {

  /**
   * This test exists purely to get the line coverage up above 95%.  There is a non-exception path that we will never experience in normal usage, so
   * I'm simulating this in the test case.  The only reason this exists is to pass the minimum line coverage requirements from the maven build.
   */
  @Test
  void testTypeMirrors() {
    final var input = mock(OpenApiTest.class);
    final var harness = new OpenApiTestProcessor();

    final var output = harness.typeMirrors(input);
    Truth.assertThat(output).isEmpty();
  }

}
