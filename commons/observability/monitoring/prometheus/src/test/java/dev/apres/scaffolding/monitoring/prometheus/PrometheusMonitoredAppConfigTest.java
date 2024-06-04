package dev.apres.scaffolding.monitoring.prometheus;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class PrometheusMonitoredAppConfigTest extends BaseTest {

  @Test
  void testDefaultConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().monitoring())
        .isEqualTo(_PrometheusMonitoringConfig.builder().build());
  }

  @Test
  void testGetPrometheusConfig() throws Exception {
    Truth.assertThat(_PrometheusMonitoringConfig.builder().build().micrometer().get("key")).isNull();
  }

  @Model
  interface TestConfig extends PrometheusMonitoredAppConfig {}

}
