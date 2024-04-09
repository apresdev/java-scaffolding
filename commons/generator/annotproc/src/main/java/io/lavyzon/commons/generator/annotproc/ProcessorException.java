package io.lavyzon.commons.generator.annotproc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.exception.ParameterizedRuntimeException;
import io.lavyzon.commons.message.Message;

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
