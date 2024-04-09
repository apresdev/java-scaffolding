package dev.apres.scaffolding.message;

import javax.annotation.Nonnull;

/**
 * A simple wrapper around a message, error or otherwise.
 */
@FunctionalInterface
public interface Message {

  /**
   * The message.
   *
   * @return the message
   */
  @Nonnull
  String message();

}
