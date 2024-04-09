package dev.apres.commons.serde;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.commons.exception.ParameterizedRuntimeException;
import dev.apres.commons.message.Message;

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
