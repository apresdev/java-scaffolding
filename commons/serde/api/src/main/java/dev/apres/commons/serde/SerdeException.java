package dev.apres.scaffolding.serde;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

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
