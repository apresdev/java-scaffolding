package dev.apres.scaffolding.type;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.test.BaseTest;

class NullTypeTest extends BaseTest {

  @Test
  void testName() throws Exception {
    Truth.assertThat(NullType.INSTANCE.name()).isEqualTo("null");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(NullType.INSTANCE.javaType()).isEqualTo(Null.class);
  }

  @Test
  void testCastNull() throws Exception {
    Object obj = NullType.INSTANCE.cast(null);
    Truth.assertThat(obj).isEqualTo(Null.INSTANCE);
  }

  @Test
  void testCastNullMarker() throws Exception {
    Object obj = NullType.INSTANCE.cast(Null.INSTANCE);
    Truth.assertThat(obj).isEqualTo(Null.INSTANCE);
  }

  @Test
  void testCastNotNull() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> NullType.INSTANCE.cast(new Object()));
  }

}
