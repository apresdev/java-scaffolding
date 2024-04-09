package dev.apres.scaffolding.monitoring.otlp;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.monitoring.MonitoredAppConfig;

public interface OtlpMonitoredAppConfig extends MonitoredAppConfig {

  @Nonnull
  @Override
  OtlpMonitoringConfig monitoring();

}
