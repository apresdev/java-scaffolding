package io.lavyzon.commons.tracing.otel;

import javax.annotation.Nonnull;

import io.lavyzon.commons.tracing.TracedAppConfig;

public interface OtelTracedAppConfig extends TracedAppConfig {

  @Nonnull
  @Override
  default OtelTracingConfig tracing() {
    return _OtelTracingConfig.builder().build();
  }

}
