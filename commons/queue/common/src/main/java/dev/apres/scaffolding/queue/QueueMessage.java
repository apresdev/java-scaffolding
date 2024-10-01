package dev.apres.scaffolding.queue;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface QueueMessage {

  /**
   * The message identifier.
   *
   * @return the message identifier.
   */
  @Nonnull
  String id();

  /**
   * Returns the message payload.
   *
   * @return the message payload.
   */
  @Nonnull
  String payload();

}
