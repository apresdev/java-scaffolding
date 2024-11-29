package dev.apres.scaffolding.patterns.command;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class DelegatedCommandTest extends BaseTest {

  @SuppressWarnings("unchecked")
  @Test
  void testInvoke() {
    final Command<Void> delegate = mock(Command.class);
    final var harness = new DelegatedCommand<>(delegate);

    harness.invoke();
    verify(delegate, times(1)).invoke();

  }

}
