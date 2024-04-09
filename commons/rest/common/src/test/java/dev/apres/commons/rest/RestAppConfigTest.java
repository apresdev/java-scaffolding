package dev.apres.scaffolding.rest;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class RestAppConfigTest extends BaseTest {

  @Test
  void testDefaultMonitoringConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().rest())
        .isEqualTo(_RestConfig.builder().build());
  }

  @Model
  interface TestConfig extends RestAppConfig {}

}
