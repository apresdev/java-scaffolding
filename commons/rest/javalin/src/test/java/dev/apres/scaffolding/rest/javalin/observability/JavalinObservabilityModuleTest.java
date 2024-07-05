package dev.apres.scaffolding.rest.javalin.observability;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.JavalinMetricsEndpointModule;
import dev.apres.scaffolding.test.BaseTest;

class JavalinObservabilityModuleTest extends BaseTest {

  @Test
  void testMetricEndpointRegex() throws Exception {
    Truth.assertThat(JavalinMetricsEndpointModule.provideMetricsEndpointPath()).isEqualTo("/v1/metrics/.*");
  }

}
