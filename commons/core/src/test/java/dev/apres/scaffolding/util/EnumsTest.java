package dev.apres.scaffolding.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class EnumsTest extends BaseTest implements TestUtilities {

  enum MyTest {
    One,
    TWO,
    three,
    twentyOne,
    TwentyTwo,
    // Unfortunately, this will never be find-able
    twentyTwo
  }

  @Test
  void testFromNameNullClass() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> Enums.fromName(null, "value")
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("class must not be null");
  }

  @Test
  void testFromNameNullName() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> Enums.fromName(MyTest.class, null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("name must not be null");
  }

  @Test
  void testFromNameEmptyName() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> Enums.fromName(MyTest.class, "")
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("name must not be empty");
  }

  @Test
  void testFromName() {
    Truth.assertThat(Enums.fromName(MyTest.class, "one")).hasValue(MyTest.One);
    Truth.assertThat(Enums.fromName(MyTest.class, "Two")).hasValue(MyTest.TWO);
    Truth.assertThat(Enums.fromName(MyTest.class, "THREE")).hasValue(MyTest.three);
    Truth.assertThat(Enums.fromName(MyTest.class, "TwentyOne")).hasValue(MyTest.twentyOne);
    Truth.assertThat(Enums.fromName(MyTest.class, "Four")).isEmpty();

    // This is an antipattern test.  We should never have case-insensitive duplicate enum values, however if we do, it "should" find the
    // case-sensitive match
    Truth.assertThat(Enums.fromName(MyTest.class, "TwentyTwo")).hasValue(MyTest.TwentyTwo);
    Truth.assertThat(Enums.fromName(MyTest.class,  "twentyTwo")).hasValue(MyTest.twentyTwo);

    // If we must default to case-insensitive AND there are multiple possible matches, it should return the "first" match in the enum.
    Truth.assertThat(Enums.fromName(MyTest.class, "twentytwo")).hasValue(MyTest.TwentyTwo);
  }

}
