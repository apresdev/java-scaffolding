package dev.apres.scaffolding.concurrent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

public class ConcurrentException extends ParameterizedRuntimeException {

  public ConcurrentException(@Nonnull Message message) {
    super(message);
  }

  public ConcurrentException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public ConcurrentException(@Nonnull String message) {
    super(message);
  }

  public ConcurrentException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
