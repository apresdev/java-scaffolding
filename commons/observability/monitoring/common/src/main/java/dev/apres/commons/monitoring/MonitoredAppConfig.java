package dev.apres.scaffolding.monitoring;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.AppConfig;

public interface MonitoredAppConfig extends AppConfig {

  @Nonnull
  default MonitoringConfig monitoring() {
    return _MonitoringConfig.builder().build();
  }

}
