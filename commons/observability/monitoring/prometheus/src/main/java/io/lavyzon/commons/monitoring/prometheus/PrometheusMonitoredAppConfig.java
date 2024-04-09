package io.lavyzon.commons.monitoring.prometheus;

import javax.annotation.Nonnull;

import io.lavyzon.commons.monitoring.MonitoredAppConfig;

public interface PrometheusMonitoredAppConfig extends MonitoredAppConfig {

  @Nonnull
  @Override
  default PrometheusMonitoringConfig monitoring() {
    return _PrometheusMonitoringConfig.builder().build();
  }

}
