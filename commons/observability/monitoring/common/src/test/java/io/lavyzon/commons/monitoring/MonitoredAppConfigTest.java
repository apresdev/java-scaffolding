package io.lavyzon.commons.monitoring;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.test.BaseTest;

class MonitoredAppConfigTest extends BaseTest {

  @Test
  void testDefaultMonitoringConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().monitoring())
        .isEqualTo(_MonitoringConfig.builder().build());
  }

  @Model
  interface TestConfig extends MonitoredAppConfig {}

}
