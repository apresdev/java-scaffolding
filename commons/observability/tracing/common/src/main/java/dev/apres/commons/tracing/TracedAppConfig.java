package dev.apres.scaffolding.tracing;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.AppConfig;

public interface TracedAppConfig extends AppConfig {

  @Nonnull
  default TracingConfig tracing() {
    return _TracingConfig.builder().build();
  }

}
