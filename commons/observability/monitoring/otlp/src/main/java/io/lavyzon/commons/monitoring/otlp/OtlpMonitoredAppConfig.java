package io.lavyzon.commons.monitoring.otlp;

import javax.annotation.Nonnull;

import io.lavyzon.commons.monitoring.MonitoredAppConfig;

public interface OtlpMonitoredAppConfig extends MonitoredAppConfig {

  @Nonnull
  @Override
  OtlpMonitoringConfig monitoring();

}
