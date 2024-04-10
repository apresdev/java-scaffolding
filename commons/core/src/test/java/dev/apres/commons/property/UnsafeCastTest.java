package dev.apres.scaffolding.property;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class UnsafeCastTest extends BaseTest implements TestUtilities {

  @Test
  void testInvalidCast() throws Exception {
    Assertions.assertThrows(ClassCastException.class, () -> UnsafeCast.castToTypeOf(new Object(), "string"));
  }

  @Test
  void testCastNullValue() throws Exception {
    Assertions.assertThrows(ClassCastException.class, () -> UnsafeCast.cast(null, String.class));
  }

}
