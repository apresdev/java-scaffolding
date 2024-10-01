package dev.apres.scaffolding.queue.sqs;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.queue.BaseQueueConnectorProvider;
import dev.apres.scaffolding.queue.QueueConnector;
import dev.apres.scaffolding.util.Check;

@Singleton
    /* default */ class SqsConnectorProvider
    extends BaseQueueConnectorProvider<SqsConfig> {

  private MonitoringManager monitoringManager;

  @Inject
    /* default */ SqsConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected QueueConnector connector(@Nonnull final SqsConfig config) {
    Check.notNull(config, "config");
    final var connector = new SqsConnector(config, monitoringManager);
    //    connector.configure(serde);
    connector.init();

    return connector;
  }

  @Inject
    /* default */ void configure(
      @Nonnull final MonitoringManager monitoringManager
  ) {
    this.monitoringManager = monitoringManager;
  }

}
