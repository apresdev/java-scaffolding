package dev.apres.scaffolding.exception;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;

/**
 * Generic parameterized runtime exception when an invalid argument, parameter or assertion is provided.
 */
public class InvalidArgumentException extends ParameterizedRuntimeException {

  public InvalidArgumentException(@Nonnull Message message) {
    super(message);
  }

  public InvalidArgumentException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public InvalidArgumentException(@Nonnull String message) {
    super(message);
  }

  public InvalidArgumentException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
