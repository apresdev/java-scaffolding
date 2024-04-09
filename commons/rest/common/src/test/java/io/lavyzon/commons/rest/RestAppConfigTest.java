package io.lavyzon.commons.rest;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.test.BaseTest;

class RestAppConfigTest extends BaseTest {

  @Test
  void testDefaultMonitoringConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().rest())
        .isEqualTo(_RestConfig.builder().build());
  }

  @Model
  interface TestConfig extends RestAppConfig {}

}
