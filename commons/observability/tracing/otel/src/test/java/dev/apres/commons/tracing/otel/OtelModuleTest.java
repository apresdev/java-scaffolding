package io.lavyzon.commons.tracing.otel;

import com.google.common.truth.Truth;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.test.BaseTest;
import io.lavyzon.commons.tracing.otel.OtelModule.OtelTracerModule;

class OtelModuleTest extends BaseTest {

  @Test
  void testAlwaysSample() throws Exception {
    Truth.assertThat(OtelTracerModule.provideSampler(_OtelTracingConfig.builder().build()))
        .isEqualTo(Sampler.alwaysOn());
  }

  @Test
  void testNeverSample() throws Exception {
    Truth.assertThat(OtelTracerModule.provideSampler(_OtelTracingConfig.builder().samplingRate(0.0).build()))
        .isEqualTo(Sampler.alwaysOff());
  }

  @Test
  void testSamplingRate() throws Exception {
    Truth.assertThat(OtelTracerModule.provideSampler(_OtelTracingConfig.builder().samplingRate(0.1).build()))
        .isEqualTo(Sampler.traceIdRatioBased(0.1));
  }

}
