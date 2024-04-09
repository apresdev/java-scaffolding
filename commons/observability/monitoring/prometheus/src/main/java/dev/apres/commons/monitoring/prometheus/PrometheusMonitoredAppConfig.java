package dev.apres.scaffolding.monitoring.prometheus;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.monitoring.MonitoredAppConfig;

public interface PrometheusMonitoredAppConfig extends MonitoredAppConfig {

  @Nonnull
  @Override
  default PrometheusMonitoringConfig monitoring() {
    return _PrometheusMonitoringConfig.builder().build();
  }

}
