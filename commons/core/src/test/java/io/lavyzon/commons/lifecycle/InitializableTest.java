package io.lavyzon.commons.lifecycle;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.test.BaseTest;

class InitializableTest extends BaseTest {

  @Test
  void testDefaultOrder() throws Exception {
    Truth.assertThat(new Initializable() {
      @Override
      public void init() {
        // noop
      }
    }.order()).isEqualTo(0);
  }

}
