package dev.apres.scaffolding.tracing;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class TracedAppConfigTest extends BaseTest {

  @Test
  void testDefaultTracingConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().tracing())
        .isEqualTo(_TracingConfig.builder().build());
  }

  @Model
  interface TestConfig extends TracedAppConfig {}

}
