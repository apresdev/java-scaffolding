package dev.apres.scaffolding.tracing.otel;

import java.util.List;
import java.util.Set;
import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;
import io.micrometer.tracing.BaggageManager;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.otel.bridge.EventListener;
import io.micrometer.tracing.otel.bridge.EventPublishingContextWrapper;
import io.micrometer.tracing.otel.bridge.OtelBaggageManager;
import io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext;
import io.micrometer.tracing.otel.bridge.OtelPropagator;
import io.micrometer.tracing.otel.bridge.OtelTracer;
import io.micrometer.tracing.otel.bridge.OtelTracer.EventPublisher;
import io.micrometer.tracing.otel.bridge.Slf4JBaggageEventListener;
import io.micrometer.tracing.otel.bridge.Slf4JEventListener;
import io.micrometer.tracing.propagation.Propagator;
import io.opentelemetry.api.baggage.propagation.W3CBaggagePropagator;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.ContextStorage;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.contrib.awsxray.propagator.AwsXrayPropagator;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.samplers.Sampler;

import dev.apres.scaffolding.tracing.TracingModule;

@Module(includes = TracingModule.class)
public interface OtelModule {

  @Multibinds
  Set<EventListener> multiBindEventListeners();

  @Multibinds
  Set<TextMapPropagator> multiBindTextMapPropagators();

  @Provides
  @Singleton
  static OtelCurrentTraceContext provideOtelContext() {
    return new OtelCurrentTraceContext();
  }

  @Provides
  @Singleton
  static BaggageManager provideOtelBaggageManager(OtelCurrentTraceContext context) {
    return new OtelBaggageManager(context, List.of(), List.of()); // todo get tags from config?
  }

  @Provides
  @Singleton
  static EventPublisher provideEventPublisher(Set<EventListener> listeners) {

    return event -> listeners.forEach(listener -> listener.onEvent(event));
  }

  @Provides
  @Singleton
  static Tracer provideMicrometerOtelTracer(
      OpenTelemetryConfigurator configurator,
      OtelCurrentTraceContext context,
      EventPublisher publisher,
      BaggageManager baggageManager
  ) {
    ContextStorage.addWrapper(new EventPublishingContextWrapper(publisher));
    return new OtelTracer(configurator.otelTracer(), context, publisher, baggageManager);
  }

  @Provides
  @Singleton
  static ContextPropagators provideOtelPropagator(Set<TextMapPropagator> propagators) {
    return ContextPropagators.create(TextMapPropagator.composite(propagators));
  }

  @Provides
  @Singleton
  static Propagator provideMicrometerPropagator(ContextPropagators otelPropagator, OpenTelemetryConfigurator configurator) {
    return new OtelPropagator(otelPropagator, configurator.otelTracer());
  }

  @Module
  interface OtelTracerModule {

    @Multibinds
    Set<SpanProcessor> bindSpanProcessors();

    @Binds
    OpenTelemetryConfigurator bindDefaultOtelConfigurator(DefaultOpenTelemetryConfigurator configurator);

    @Provides
    @Singleton
    @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
    static Sampler provideSampler(OtelTracingConfig config) {
      double rate = config.samplingRate();
      if (rate >= 1.0) {
        return Sampler.alwaysOn();
      }
      if (rate <= 0.0) {
        return Sampler.alwaysOff();
      }
      return Sampler.traceIdRatioBased(rate);
    }

  }

  @Module
  interface OtelSlf4jListenerModule {

    @Provides
    @Singleton
    @IntoSet
    static EventListener provideSlf4jEventListener() {
      return new Slf4JEventListener();
    }

    @Provides
    @Singleton
    @IntoSet
    static EventListener provideSlf4jBaggageEventListener(OtelTracingConfig config) {
      return new Slf4JBaggageEventListener(List.copyOf(config.baggageToMdc()));
    }

  }

  @Module
  interface OtelW3cPropagatorsModule {

    @Provides
    @IntoSet
    static TextMapPropagator provideW3cPropagator() {
      return W3CTraceContextPropagator.getInstance();
    }

    @Provides
    @IntoSet
    static TextMapPropagator provideW3cBaggagePropagator() {
      return W3CBaggagePropagator.getInstance();
    }

  }

  @Module
  interface OtelAwsXrayPropagatorsModule {

    @Provides
    @IntoSet
    static TextMapPropagator provideAwsXrayPropagator() {
      return AwsXrayPropagator.getInstance();
    }

  }

  @Module(
      includes = {
          OtelModule.class,
          OtelTracerModule.class,
          OtelSlf4jListenerModule.class,
          OtelW3cPropagatorsModule.class
      }
  )
  interface OtelDefaultModule {}

}
