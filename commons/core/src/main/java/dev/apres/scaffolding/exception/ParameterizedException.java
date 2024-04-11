package dev.apres.scaffolding.exception;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.UserMessage;

/**
 * Exception, runtime or checked, where the message is not a simple string but rather a message wrapped in a {@link Message}, where implementations
 * can be a {@link dev.apres.scaffolding.message.ParameterizedMessage}, where the message is a pattern with placeholders and parameters.
 *
 * <p>Using this avoids string concatenation when preparing the exception message, and can also delay the evaluation of expensive parameters until
 * the exception message is actually needed, if it is.
 */
public interface ParameterizedException {

  /**
   * The wrapped error message, possibly parameterize.
   *
   * @return the message
   */
  @Nonnull
  Message message();

  @Nonnull
  default String messageToLog() {
    Message msg = message();
    return msg instanceof UserMessage userMessage ? userMessage.details().message() : msg.message();
  }

}
