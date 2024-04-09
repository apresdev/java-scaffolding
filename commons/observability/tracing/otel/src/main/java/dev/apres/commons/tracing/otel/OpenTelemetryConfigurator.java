package dev.apres.commons.tracing.otel;

import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;

public interface OpenTelemetryConfigurator {

  OpenTelemetrySdk otel();

  Tracer otelTracer();

}
