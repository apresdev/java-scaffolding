package dev.apres.scaffolding.queue;

/**
 * A {@link QueueConsumer} consumes messages from a queue.  A {@link QueueConsumer} normally triggers some form of business process when an event
 * occurs.
 *
 * <p>The only supported behaviour currently is to auto-commit every message.  As such it is assumed that all calls to
 * {@link QueueConsumer#consume(QueueMessage)} that does not throw a {@link QueueConsumerException} can be committed in the underlying message
 * broker.
 */
public interface QueueConsumer {

  /**
   * Consumes a {@link QueueMessage}.
   *
   * @param message the {@link QueueMessage}.
   * @throws QueueConsumerException is an error occurred while consuming the message.
   */
  void consume(QueueMessage message);

}
