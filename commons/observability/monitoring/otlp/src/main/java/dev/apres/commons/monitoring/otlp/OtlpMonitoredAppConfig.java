package dev.apres.commons.monitoring.otlp;

import javax.annotation.Nonnull;

import dev.apres.commons.monitoring.MonitoredAppConfig;

public interface OtlpMonitoredAppConfig extends MonitoredAppConfig {

  @Nonnull
  @Override
  OtlpMonitoringConfig monitoring();

}
