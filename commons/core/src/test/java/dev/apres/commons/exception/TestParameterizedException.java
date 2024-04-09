package dev.apres.scaffolding.exception;

import java.lang.reflect.Constructor;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.test.TestHelper;

public interface TestParameterizedException extends TestHelper {

  enum Constructors {
    MESSAGE,
    MESSAGE_AND_CAUSE,
    STRING_MESSAGE,
    STRING_MESSAGE_AND_CAUSE
  }

  default Flags<Constructors> constructors() {
    return EnumFlags.of(Constructors.MESSAGE, Constructors.MESSAGE_AND_CAUSE, Constructors.STRING_MESSAGE, Constructors.STRING_MESSAGE_AND_CAUSE);
  }

  @Test
  default void testMessage() throws Exception {
    Assumptions.assumeTrue(constructors().has(Constructors.MESSAGE), "Exception doesn't  have a constructor with a message only");
    Message message = () -> "error";
    Exception ex = constructor(Message.class).newInstance(message);
    Truth.assertThat(ex).hasMessageThat().isEqualTo("error");
    Truth.assertThat(ex.getLocalizedMessage()).isEqualTo("error");
    Truth.assertThat(ex).hasCauseThat().isNull();
    Truth.assertThat(ex).isInstanceOf(ParameterizedException.class);
    Truth.assertThat(((ParameterizedException) ex).message()).isSameInstanceAs(message);
  }

  @Test
  default void testMessageAndCause() throws Exception {
    Assumptions.assumeTrue(constructors().has(Constructors.MESSAGE_AND_CAUSE), "Exception doesn't have a constructor with a cause");
    Message message = () -> "error";
    Exception cause = new Exception("cause");
    Exception ex = constructor(Message.class, Throwable.class).newInstance(message, cause);
    Truth.assertThat(ex).hasMessageThat().isEqualTo("error");
    Truth.assertThat(ex.getLocalizedMessage()).isEqualTo("error");
    Truth.assertThat(ex).hasCauseThat().isSameInstanceAs(cause);
    Truth.assertThat(ex).isInstanceOf(ParameterizedException.class);
    Truth.assertThat(((ParameterizedException) ex).message()).isSameInstanceAs(message);
  }

  @Test
  default void testStringMessage() throws Exception {
    Assumptions.assumeTrue(constructors().has(Constructors.STRING_MESSAGE), "Exception doesn't  have a constructor with a string message only");
    Exception ex = constructor(String.class).newInstance("error");
    Truth.assertThat(ex).hasMessageThat().isEqualTo("error");
    Truth.assertThat(ex.getLocalizedMessage()).isEqualTo("error");
    Truth.assertThat(ex).hasCauseThat().isNull();
    Truth.assertThat(ex).isInstanceOf(ParameterizedException.class);
    Truth.assertThat(((ParameterizedException) ex).message().message()).isEqualTo("error");
  }

  @Test
  default void testStringMessageAndCause() throws Exception {
    Assumptions.assumeTrue(
        constructors().has(Constructors.MESSAGE_AND_CAUSE),
        "Exception doesn't have a constructor with a string message and a cause"
    );
    Exception cause = new Exception("cause");
    Exception ex = constructor(String.class, Throwable.class).newInstance("error", cause);
    Truth.assertThat(ex).hasMessageThat().isEqualTo("error");
    Truth.assertThat(ex.getLocalizedMessage()).isEqualTo("error");
    Truth.assertThat(ex).hasCauseThat().isSameInstanceAs(cause);
    Truth.assertThat(ex).isInstanceOf(ParameterizedException.class);
    Truth.assertThat(((ParameterizedException) ex).message().message()).isEqualTo("error");
  }

  @Test
  default void testUserMessage() throws Exception {
    Message message = UserMessage.of("error1", SimpleMessage.of("details {}", "param"), "user msg {}", "param");
    Exception ex;
    if (constructors().has(Constructors.MESSAGE)) {
      ex = constructor(Message.class).newInstance(message);
    } else {
      ex = constructor(Message.class, Throwable.class).newInstance(message, new Exception("cause"));
    }
    Truth.assertThat(ex).hasMessageThat().isEqualTo("details param");
    Truth.assertThat(ex.getLocalizedMessage()).isEqualTo("details param");
  }

  private Constructor<? extends Exception> constructor(Class<?>... parameterTypes) throws Exception {
    Class<? extends Exception> testedException = inferTestedClass();
    Constructor<? extends Exception> constructor = testedException.getDeclaredConstructor(parameterTypes);
    constructor.setAccessible(true);
    return constructor;
  }

}
