package dev.apres.scaffolding.patterns.chain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class ChainOfResponsibilityTest extends BaseTest {

  @Test
  void testConstructNullHandlers() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ChainOfResponsibility<>(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("handlers must not be null");
  }

  @Test
  void testHandleNull() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ChainOfResponsibility<>(List.of()).handle(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("request must not be null");
  }

  @Test
  void testChain() {
    final var handler = new ChainOfResponsibility<Integer>(
        List.of(
            i -> i + 2,
            i -> i * 3,
            i -> i - 1
        )
    );

    Truth.assertThat(handler.handle(1)).isEqualTo(8);
    Truth.assertThat(handler.handle(2)).isEqualTo(11);
  }

}
