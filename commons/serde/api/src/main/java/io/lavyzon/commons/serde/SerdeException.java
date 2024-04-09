package io.lavyzon.commons.serde;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.exception.ParameterizedRuntimeException;
import io.lavyzon.commons.message.Message;

public class SerdeException extends ParameterizedRuntimeException {

  public SerdeException(@Nonnull Message message) {
    super(message);
  }

  public SerdeException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public SerdeException(@Nonnull String message) {
    super(message);
  }

  public SerdeException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
