package dev.apres.scaffolding.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class CheckTest extends BaseTest implements TestUtilities {

  private static final Message MSG = () -> "error";

  @Test
  void testNotNullConditionMet() {
    Assertions.assertDoesNotThrow(() -> Check.notNull("not-null", "valid"));
  }

  @Test
  void testNotNullConditionNotMet() {
    InvalidArgumentException ex = assertThrows(InvalidArgumentException.class, () -> Check.notNull(null, "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be null");
  }

  @Test
  void testNotEmptyConditionMet() {
    Assertions.assertDoesNotThrow(() -> Check.notEmpty("not-empty", "valid"));
    Assertions.assertDoesNotThrow(() -> Check.notEmpty(new String[] { "not-empty" }, "valid"));
    Assertions.assertDoesNotThrow(() -> Check.notEmpty(List.of("not-empty"), "valid"));
    Assertions.assertDoesNotThrow(() -> Check.notEmpty(Map.of("key", "value"), "valid"));
  }

  @Test
  void testNotEmptyConditionNotMet() {
    InvalidArgumentException ex;

    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty((String) null, "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be null");
    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty((String[]) null, "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be null");
    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty((List<String>) null, "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be null");
    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty((Map<String, String>) null, "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be null");

    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty("", "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be empty");
    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty(new String[] {}, "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be empty");
    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty(List.of(), "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be empty");
    ex = assertThrows(InvalidArgumentException.class, () -> Check.notEmpty(Map.of(), "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must not be empty");
  }

  @Test
  void testMatchesConditionMet() {
    Assertions.assertDoesNotThrow(() -> Check.matches(Pattern.compile("[a-z]+"), "word", "valid"));
  }

  @Test
  void testMatchesConditionNotMet() {
    InvalidArgumentException ex = assertThrows(InvalidArgumentException.class, () -> Check.matches(Pattern.compile("[a-z]+"), "123", "foo"));
    Truth.assertThat(ex).hasMessageThat().isEqualTo("foo must match pattern [a-z]+");
  }

  @Test
  void testConditionMet() throws Exception {
    Assertions.assertDoesNotThrow(() -> Check.that(true).otherwise(() -> MSG));
  }

  @Test
  void testConditionNotMet() throws Exception {
    InvalidArgumentException ex = assertThrows(InvalidArgumentException.class, () -> Check.that(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testConditionNotMetExceptionConstructor() throws Exception {
    UnsupportedBranchException ex = assertThrows(UnsupportedBranchException.class, () -> Check
        .that(false)
        .otherwise(() -> MSG, UnsupportedBranchException::new));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testConditionNotMetCustomException() throws Exception {
    UnsupportedBranchException ex = assertThrows(UnsupportedBranchException.class, () -> Check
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
    InvalidArgumentException ex = assertThrows(InvalidArgumentException.class, () -> Check.that(false).or(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testAndConditionMet() throws Exception {
    Assertions.assertDoesNotThrow(() -> Check.that(true).and(true).otherwise(() -> MSG));
  }

  @Test
  void testAndConditionNotMet() throws Exception {
    InvalidArgumentException ex = assertThrows(InvalidArgumentException.class, () -> Check.that(true).and(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testAndAllConditionNotMet() throws Exception {
    InvalidArgumentException ex = assertThrows(InvalidArgumentException.class, () -> Check.that(false).and(false).otherwise(() -> MSG));
    Truth.assertThat(ex.message()).isSameInstanceAs(MSG);
  }

  @Test
  void testHandleConditionMet() throws Exception {
    AtomicReference<Message> error = new AtomicReference<>();
    Consumer<Message> handler = error::set;
    Check.that(true)
        .otherwiseHandle(() -> SimpleMessage.of("error"), handler);
    Truth.assertThat(error.get()).isNull();
  }

  @Test
  void testHandleConditionNotMet() throws Exception {
    AtomicReference<Message> error = new AtomicReference<>();
    Consumer<Message> handler = error::set;
    Check.that(false)
        .otherwiseHandle(() -> SimpleMessage.of("error"), handler);
    Truth.assertThat(error.get()).isEqualTo(SimpleMessage.of("error"));
  }

}
