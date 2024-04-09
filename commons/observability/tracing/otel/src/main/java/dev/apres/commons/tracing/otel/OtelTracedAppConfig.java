package dev.apres.scaffolding.tracing.otel;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.tracing.TracedAppConfig;

public interface OtelTracedAppConfig extends TracedAppConfig {

  @Nonnull
  @Override
  default OtelTracingConfig tracing() {
    return _OtelTracingConfig.builder().build();
  }

}
