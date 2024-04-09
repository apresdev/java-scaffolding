package dev.apres.scaffolding.generator.annotproc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

public class ProcessorException extends ParameterizedRuntimeException {

  public ProcessorException(@Nonnull Message message) {
    super(message);
  }

  public ProcessorException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public ProcessorException(@Nonnull String message) {
    super(message);
  }

  public ProcessorException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
