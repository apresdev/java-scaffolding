package io.lavyzon.commons.type;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.exception.ParameterizedRuntimeException;
import io.lavyzon.commons.message.Message;

public class TypeException extends ParameterizedRuntimeException {

  public TypeException(@Nonnull Message message) {
    super(message);
  }

  public TypeException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public TypeException(@Nonnull String message) {
    super(message);
  }

  public TypeException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
