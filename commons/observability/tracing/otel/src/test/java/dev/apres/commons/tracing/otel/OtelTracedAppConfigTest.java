package dev.apres.commons.tracing.otel;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.test.BaseTest;

class OtelTracedAppConfigTest extends BaseTest {

  @Test
  void testDefaultTracingConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().tracing())
        .isEqualTo(_OtelTracingConfig.builder().build());
  }

  @Model
  interface TestConfig extends OtelTracedAppConfig {}

}
