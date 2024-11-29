package dev.apres.scaffolding.patterns.command;

import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class BaseCommandTest extends BaseTest implements Invoker {

  @Test
  void testConstructorNullReceiver() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new StringLengthCommand(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("receiver must not be null");
  }

  @Test
  void testCommand() {
    Truth.assertThat(invoke(new StringLengthCommand("12345"))).isEqualTo(5);
  }

  static class StringLengthCommand extends BaseCommand<Integer, String> {

    /**
     * Creates an instance of a BaseCommand.
     *
     * @param receiver The receiver that does the work when the command is called.
     */
    protected StringLengthCommand(@Nonnull final String receiver) {
      super(receiver);
    }

    @Override
    public Integer invoke() {
      return this.receiver.length();
    }

  }

}
