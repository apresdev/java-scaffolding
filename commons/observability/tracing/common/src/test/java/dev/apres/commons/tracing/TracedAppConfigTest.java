package dev.apres.commons.tracing;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.test.BaseTest;

class TracedAppConfigTest extends BaseTest {

  @Test
  void testDefaultTracingConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().tracing())
        .isEqualTo(_TracingConfig.builder().build());
  }

  @Model
  interface TestConfig extends TracedAppConfig {}

}
