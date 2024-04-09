package io.lavyzon.commons.monitoring.prometheus;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.test.BaseTest;

class PrometheusMonitoredAppConfigTest extends BaseTest {

  @Test
  void testDefaultConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().monitoring())
        .isEqualTo(_PrometheusMonitoringConfig.builder().build());
  }

  @Model
  interface TestConfig extends PrometheusMonitoredAppConfig {}

}
