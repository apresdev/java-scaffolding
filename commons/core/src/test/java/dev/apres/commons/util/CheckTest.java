package dev.apres.scaffolding.util;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class CheckTest extends BaseTest implements TestUtilities {

  private static final Message MSG = () -> "error";

  @Test
  void testConditionMet() throws Exception {
    Assertions.assertDoesNotThrow(() -> Check.that(true).otherwise(() -> MSG));
  }

  @Test
  void testConditionNotMet() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> Check.that(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testConditionNotMetExceptionConstructor() throws Exception {
    UnsupportedBranchException ex = Assertions.assertThrows(UnsupportedBranchException.class, () -> Check
        .that(false)
        .otherwise(() -> MSG, UnsupportedBranchException::new));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testConditionNotMetCustomException() throws Exception {
    UnsupportedBranchException ex = Assertions.assertThrows(UnsupportedBranchException.class, () -> Check
        .that(false)
        .otherwise(() -> MSG, UnsupportedBranchException::new));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testOrConditionMet() throws Exception {
    Assertions.assertDoesNotThrow(() -> Check.that(false).or(true).otherwise(() -> MSG));
  }

  @Test
  void testOrAllConditionMet() throws Exception {
    Assertions.assertDoesNotThrow(() -> Check.that(true).or(true).otherwise(() -> MSG));
  }

  @Test
  void testOrConditionNotMet() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> Check.that(false).or(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testAndConditionMet() throws Exception {
    Assertions.assertDoesNotThrow(() -> Check.that(true).and(true).otherwise(() -> MSG));
  }

  @Test
  void testAndConditionNotMet() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> Check.that(true).and(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testAndAllConditionNotMet() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> Check.that(false).and(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

}
