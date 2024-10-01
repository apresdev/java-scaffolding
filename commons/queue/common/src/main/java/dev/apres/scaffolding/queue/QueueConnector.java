package dev.apres.scaffolding.queue;

import dev.apres.scaffolding.lifecycle.Terminable;

public interface QueueConnector extends Terminable {

  QueueConsumerSubscription subscribe(QueueConsumer consumer);

}
