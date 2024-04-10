package dev.apres.scaffolding.exception;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Generic checked exception that implements {@link ParameterizedException}.
 */
public abstract class ParameterizedCheckedException extends Exception implements ParameterizedException {

  private final Message message;

  protected ParameterizedCheckedException(@Nonnull Message message) {
    this(message, null);
  }

  protected ParameterizedCheckedException(@Nonnull Message message, @Nullable Throwable cause) {
    super(cause);
    this.message = message;
  }

  protected ParameterizedCheckedException(@Nonnull String message) {
    this(SimpleMessage.of(message), null);
  }

  protected ParameterizedCheckedException(@Nonnull String message, @Nullable Throwable cause) {
    this(SimpleMessage.of(message), cause);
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
