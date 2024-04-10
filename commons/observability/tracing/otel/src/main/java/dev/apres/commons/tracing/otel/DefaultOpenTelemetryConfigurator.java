package dev.apres.scaffolding.tracing.otel;

import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.SdkTracerProviderBuilder;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import io.opentelemetry.semconv.ResourceAttributes;

import dev.apres.scaffolding.lifecycle.Terminable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.tracing.otel.OtelTracingConfig.OtelConfig;

@Singleton
/* default */ class DefaultOpenTelemetryConfigurator implements OpenTelemetryConfigurator, Terminable {

  private final OtelConfig config;
  private final OpenTelemetrySdk otel;

  @Inject
  /* default */ DefaultOpenTelemetryConfigurator(
      OtelConfig config,
      Set<SpanProcessor> spanProcessors,
      ContextPropagators propagators,
      Sampler sampler
  ) {
    super();
    this.config = config;
    this.otel = build(config, spanProcessors, propagators, sampler);
  }

  @Override
  public OpenTelemetrySdk otel() {
    return otel;
  }

  @Override
  public Tracer otelTracer() {
    return otel.getTracerProvider().get(config.scopeName(), config.scopeVersion());
  }

  @Override
  public void terminate() {
    otel.shutdown();
  }

  @Override
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Priority.LOW);
  }

  @SuppressWarnings("PMD.CloseResource")
  private static OpenTelemetrySdk build(
      OtelConfig config,
      Iterable<? extends SpanProcessor> spanProcessors,
      ContextPropagators propagators,
      Sampler sampler
  ) {
    Resource resource = Resource.getDefault()
        .merge(Resource.create(Attributes.builder()
                                   .put(ResourceAttributes.SERVICE_NAME, config.serviceName())
                                   .put(ResourceAttributes.SERVICE_VERSION, config.serviceVersion())
                                   .build()));

    SdkTracerProviderBuilder sdkTracerProviderBuilder = SdkTracerProvider.builder()
        .setResource(resource)
        .setSampler(sampler);
    for (SpanProcessor spanProcessor : spanProcessors) {
      sdkTracerProviderBuilder.addSpanProcessor(spanProcessor);
    }

    return OpenTelemetrySdk.builder()
        .setTracerProvider(sdkTracerProviderBuilder.build())
        .setPropagators(propagators)
        .build();
  }

}
