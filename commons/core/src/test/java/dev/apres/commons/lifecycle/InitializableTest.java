package dev.apres.scaffolding.lifecycle;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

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
