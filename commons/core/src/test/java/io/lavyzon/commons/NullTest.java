package io.lavyzon.commons;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.test.BaseTest;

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

}
