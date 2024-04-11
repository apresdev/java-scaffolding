package dev.apres.scaffolding.tracing.otel;

import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;

public interface OpenTelemetryConfigurator {

  OpenTelemetrySdk otel();

  Tracer otelTracer();

}
