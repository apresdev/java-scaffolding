package dev.apres.scaffolding.tracing.otel;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.test.BaseTest;

class OtelTracedAppConfigTest extends BaseTest {

  @Test
  void testDefaultTracingConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().tracing())
        .isEqualTo(_OtelTracingConfig.builder().build());
  }

  @Model
  interface TestConfig extends OtelTracedAppConfig {}

}
