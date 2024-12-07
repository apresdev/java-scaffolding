package dev.apres.scaffolding.queue;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

public class QueueConsumerException extends ParameterizedRuntimeException {

  public QueueConsumerException(@Nonnull Message message) {
    super(message);
  }

  public QueueConsumerException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public QueueConsumerException(@Nonnull String message) {
    super(message);
  }

  public QueueConsumerException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
