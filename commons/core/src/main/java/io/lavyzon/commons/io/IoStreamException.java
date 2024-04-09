package io.lavyzon.commons.io;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.exception.ParameterizedRuntimeException;
import io.lavyzon.commons.message.Message;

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
