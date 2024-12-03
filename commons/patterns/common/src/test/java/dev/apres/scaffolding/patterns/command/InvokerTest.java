package dev.apres.scaffolding.patterns.command;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class InvokerTest extends BaseTest implements Invoker {

  @Test
  void testInvokeNull() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> invoke(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("command must not be null");
  }

  @Test
  void testInvoke() {
    final var command = mock(Command.class);
    assertDoesNotThrow(() -> invoke(command));

    verify(command, times(1).description("should invoke the command")).invoke();
  }

}
