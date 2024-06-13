package dev.apres.scaffolding;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class NullTest extends BaseTest {

  @Test
  void testToString() throws Exception {
    Truth.assertThat(Null.INSTANCE.toString()).isEqualTo("null");
  }

  @Test
  void testIsNullNull() throws Exception {
    Truth.assertThat(Null.isNull(null)).isTrue();
  }

  @Test
  void testIsNullPlaceholder() throws Exception {
    Truth.assertThat(Null.isNull(Null.INSTANCE)).isTrue();
  }

  @Test
  void testIsNullOther() throws Exception {
    Truth.assertThat(Null.isNull(new Object())).isFalse();
  }

  @Test
  void testIsNotNullNull() throws Exception {
    Truth.assertThat(Null.isNotNull(null)).isFalse();
  }

  @Test
  void testIsNotNullPlaceholder() throws Exception {
    Truth.assertThat(Null.isNotNull(Null.INSTANCE)).isFalse();
  }

  @Test
  void testIsNotNullOther() throws Exception {
    Truth.assertThat(Null.isNotNull(new Object())).isTrue();
  }

}
