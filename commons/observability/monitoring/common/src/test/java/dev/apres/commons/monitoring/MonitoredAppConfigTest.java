package dev.apres.scaffolding.monitoring;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class MonitoredAppConfigTest extends BaseTest {

  @Test
  void testDefaultMonitoringConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().monitoring())
        .isEqualTo(_MonitoringConfig.builder().build());
  }

  @Model
  interface TestConfig extends MonitoredAppConfig {}

}
