package io.lavyzon.commons.property;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.test.BaseTest;
import io.lavyzon.commons.test.TestUtilities;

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
