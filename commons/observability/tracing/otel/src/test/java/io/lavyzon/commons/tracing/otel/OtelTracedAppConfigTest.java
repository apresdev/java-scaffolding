package io.lavyzon.commons.tracing.otel;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.test.BaseTest;

class OtelTracedAppConfigTest extends BaseTest {

  @Test
  void testDefaultTracingConfig() throws Exception {
    Truth.assertThat(_TestConfig.builder().process("test").build().tracing())
        .isEqualTo(_OtelTracingConfig.builder().build());
  }

  @Model
  interface TestConfig extends OtelTracedAppConfig {}

}
