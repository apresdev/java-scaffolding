package dev.apres.commons.io;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.commons.exception.ParameterizedRuntimeException;
import dev.apres.commons.message.Message;

public class IoStreamException extends ParameterizedRuntimeException {

  public IoStreamException(@Nonnull Message message) {
    super(message);
  }

  public IoStreamException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public IoStreamException(@Nonnull String message) {
    super(message);
  }

  public IoStreamException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
