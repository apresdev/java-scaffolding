package dev.apres.scaffolding.exception;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;

/**
 * Generic runtime exception that implements {@link ParameterizedException}.
 */
public abstract class ParameterizedRuntimeException extends RuntimeException implements ParameterizedException {

  private final Message message;

  protected ParameterizedRuntimeException(@Nonnull Message message) {
    this(message, null);
  }

  protected ParameterizedRuntimeException(@Nonnull Message message, @Nullable Throwable cause) {
    super(cause);
    this.message = message;
  }

  protected ParameterizedRuntimeException(@Nonnull String message) {
    this(() -> message);
  }

  protected ParameterizedRuntimeException(@Nonnull String message, @Nullable Throwable cause) {
    this(() -> message, cause);
  }

  @Override
  @Nonnull
  public Message message() {
    return message;
  }

  @Override
  public String getMessage() {
    return messageToLog();
  }

}
