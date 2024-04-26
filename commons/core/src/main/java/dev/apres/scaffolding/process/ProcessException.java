package dev.apres.scaffolding.process;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

public class ProcessException extends ParameterizedRuntimeException {

  public ProcessException(@Nonnull Message message) {
    super(message);
  }

  public ProcessException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public ProcessException(@Nonnull String message) {
    super(message);
  }

  public ProcessException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
