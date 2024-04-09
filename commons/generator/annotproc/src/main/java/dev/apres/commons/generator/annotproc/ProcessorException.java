package dev.apres.commons.generator.annotproc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.commons.exception.ParameterizedRuntimeException;
import dev.apres.commons.message.Message;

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
