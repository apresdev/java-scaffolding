package io.lavyzon.commons.tracing;

import javax.annotation.Nonnull;

import io.lavyzon.commons.config.AppConfig;

public interface TracedAppConfig extends AppConfig {

  @Nonnull
  default TracingConfig tracing() {
    return _TracingConfig.builder().build();
  }

}
