package dev.apres.commons.tracing.otel;

import javax.annotation.Nonnull;

import dev.apres.commons.tracing.TracedAppConfig;

public interface OtelTracedAppConfig extends TracedAppConfig {

  @Nonnull
  @Override
  default OtelTracingConfig tracing() {
    return _OtelTracingConfig.builder().build();
  }

}
