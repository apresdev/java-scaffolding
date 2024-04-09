package io.lavyzon.commons.monitoring.otlp;

import com.google.common.truth.Truth;
import io.micrometer.registry.otlp.OtlpConfig;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.test.BaseTest;

class OtlpMonitoringConfigTest extends BaseTest {

  @Test
  void testMicrometer() throws Exception {
    OtlpConfig config = _OtlpMonitoringConfig.builder()
        .url("https://otlp")
        .build()
        .micrometer();
    Truth.assertThat(config.get("otlp.url")).isEqualTo("https://otlp");
    Truth.assertThat(config.get("otlp.step")).isEqualTo("PT1M");
  }

}
