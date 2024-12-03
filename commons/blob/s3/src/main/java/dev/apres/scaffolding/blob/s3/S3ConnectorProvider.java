package dev.apres.scaffolding.blob.s3;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.blob.BaseBlobStoreConnectorProvider;
import dev.apres.scaffolding.blob.BlobStoreConnector;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.util.Check;

/**
 * The S3ConnectorProvider is used to create {@link S3Connector}s from {@link S3Config}.
 */
@Singleton
    /* default */ class S3ConnectorProvider
    extends BaseBlobStoreConnectorProvider<S3Config> {

  /**
   * The monitoring manager, used to register all metrics.
   */
  private MonitoringManager monitoringManager;

  /**
   * Creates an instance of an S3ConnectorProvider.
   */
  @Inject
  /* default */ S3ConnectorProvider() {
    super();
  }

  @Nonnull
  @Override
  protected BlobStoreConnector connector(@Nonnull final S3Config config) {

    Check.notNull(config, "config");

    final var connector = new S3Connector(monitoringManager, config);
    connector.init();

    return connector;

  }

  /**
   * Configures the S3ConnectorProvider.
   *
   * @param monitoringManager The monitoring manager, used to register all metrics.
   */
  @Inject
  /* default */ void configure(@Nonnull final MonitoringManager monitoringManager) {

    Check.notNull(monitoringManager, "monitoringManager");

    this.monitoringManager = monitoringManager;
  }

}
