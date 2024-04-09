package dev.apres.commons.tracing;

import javax.annotation.Nonnull;

import dev.apres.commons.config.AppConfig;

public interface TracedAppConfig extends AppConfig {

  @Nonnull
  default TracingConfig tracing() {
    return _TracingConfig.builder().build();
  }

}
