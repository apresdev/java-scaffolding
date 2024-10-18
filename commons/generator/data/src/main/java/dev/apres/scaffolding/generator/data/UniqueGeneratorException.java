package dev.apres.scaffolding.generator.data;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

public class UniqueGeneratorException extends ParameterizedRuntimeException {

  protected UniqueGeneratorException(@Nonnull final Message message) {
    super(message);
  }

  protected UniqueGeneratorException(@Nonnull final Message message, @Nullable final Throwable cause) {
    super(message, cause);
  }

  protected UniqueGeneratorException(@Nonnull final String message) {
    super(message);
  }

  protected UniqueGeneratorException(@Nonnull final String message, @Nullable final Throwable cause) {
    super(message, cause);
  }

}
