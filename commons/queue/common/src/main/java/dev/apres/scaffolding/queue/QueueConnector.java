package dev.apres.scaffolding.queue;

import dev.apres.scaffolding.lifecycle.Dependency;
import dev.apres.scaffolding.lifecycle.Terminable;

public interface QueueConnector extends Terminable, Dependency {

  QueueConsumerSubscription subscribe(QueueConsumer consumer);

}
