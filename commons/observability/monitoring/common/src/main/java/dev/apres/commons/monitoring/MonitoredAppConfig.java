package io.lavyzon.commons.monitoring;

import javax.annotation.Nonnull;

import io.lavyzon.commons.config.AppConfig;

public interface MonitoredAppConfig extends AppConfig {

  @Nonnull
  default MonitoringConfig monitoring() {
    return _MonitoringConfig.builder().build();
  }

}
