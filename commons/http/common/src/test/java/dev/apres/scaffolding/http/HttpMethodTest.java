package dev.apres.scaffolding.http;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class HttpMethodTest extends BaseTest {

  @Test
  void testEnum() throws Exception {
    Truth.assertThat(HttpMethod.values()).hasLength(9);
  }

}
