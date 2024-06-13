package dev.apres.scaffolding.util;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class OneOfsTest extends BaseTest implements TestUtilities {

  @Test
  void testOneNonNull() throws Exception {
    Assertions.assertDoesNotThrow(() -> OneOfs.nonNull(() -> () -> "error", null, "A", null));
  }

  @Test
  void testMultipleNonNull() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> OneOfs.nonNull(() -> () -> "error", "A", "B", null)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("error");
  }

  @Test
  void testOneTrue() throws Exception {
    Assertions.assertDoesNotThrow(() -> OneOfs.isTrue(() -> () -> "error", false, true, false));
  }

  @Test
  void testMultipleTrue() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> OneOfs.isTrue(() -> () -> "error", true, true, false)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("error");
  }

  @Test
  void testOneFalse() throws Exception {
    Assertions.assertDoesNotThrow(() -> OneOfs.isFalse(() -> () -> "error", true, false, true));
  }

  @Test
  void testMultipleFalse() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> OneOfs.isFalse(() -> () -> "error", false, true, false)
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("error");
  }

  @Test
  void testOneOfCustomCondition() throws Exception {
    Assertions.assertDoesNotThrow(() -> OneOfs.oneOf(
        () -> () -> "error",
        "a"::equals,
        "a", "b", "c"
    ));
  }

  @Test
  void testMultipleOfCustomCondition() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> OneOfs.oneOf(
            () -> () -> "error",
            "a"::equals,
            "a", "b", "a"
        )
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("error");
  }

}
