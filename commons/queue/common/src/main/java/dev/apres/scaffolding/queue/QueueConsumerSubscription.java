package dev.apres.scaffolding.queue;

import dev.apres.scaffolding.lifecycle.Terminable;

/**
 * A reference to an active {@link QueueConsumer} subscription.
 */
public interface QueueConsumerSubscription extends AutoCloseable, Terminable {

  // override to remove the thrown Exception from AutoCloseable
  @Override
  void close();

}
