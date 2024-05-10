package dev.apres.scaffolding.rest.generator.util;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.test.TestUtilities;

class CompilerMessagesTest implements TestUtilities {

  @Test
  void testIgnoreDuplicates() {
    final var context = mock(ProcessorContext.class);
    final var harness = CompilerMessages.ignoreDuplicates(context);

    harness.accept(SimpleMessage.of("Attempt to recreate a file foo.java"));
    verify(context, times(0)).error(any(Message.class));

    harness.accept(SimpleMessage.of("Some other error"));
    verify(context, times(1)).error(any(Message.class));
  }

}
