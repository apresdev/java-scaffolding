package dev.apres.scaffolding.rest.generator.util;

import java.util.function.Consumer;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.message.Message;

public final class CompilerMessages {

  private CompilerMessages() {
    throw new AssertionError();
  }

  public static Consumer<? super Message> ignoreDuplicates(@Nonnull final ProcessorContext context) {
    return message -> {
      // Ignore duplicates for now...
      if (!message.message().contains("Attempt to recreate a file")) {
        context.error(message);
      }
    };
  }

}
