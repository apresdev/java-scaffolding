package dev.apres.commons.monitoring.prometheus;

import javax.annotation.Nonnull;

import dev.apres.commons.monitoring.MonitoredAppConfig;

public interface PrometheusMonitoredAppConfig extends MonitoredAppConfig {

  @Nonnull
  @Override
  default PrometheusMonitoringConfig monitoring() {
    return _PrometheusMonitoringConfig.builder().build();
  }

}
