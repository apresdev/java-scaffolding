# Tracing

Provides automatic configuration for tracing using [Micrometer Tracing](https://docs.micrometer.io/tracing/reference/index.html) with a default
implementation using Open Telemetry. To use it:

* make the `AppConfig` implement `OtelTracedAppConfig`
* include [`OtelModule`](otel/src/main/java/dev.apres.scaffolding/tracing/otel/OtelModule.java) in the Dagger graph
* include `OtelTracerModule` to use the default Open Telemetry SDK configuration, or provide your own
  [`OpenTelemetryConfigurator`](otel/src/main/java/dev.apres.scaffolding/tracing/otel/OpenTelemetryConfigurator.java)
* include `OtelSlf4jListenerModule` if you want the `trace-id` and `span-id` to be added to the MDC
* include `OtelW3cPropagatorsModule` if you want to use the W3C propagators

With this, you will be able to add tracing information, using either the [Tracing API](https://docs.micrometer.io/tracing/reference/api.html) or
[Observations API](https://docs.micrometer.io/micrometer/reference/observation.html), however traces won't be published anywhere. To publish them, 
provide one of the [supported `SpanProcessor`](https://docs.micrometer.io/tracing/reference/reporters.html) to the Dagger graph. For instance to 
publish traces to Zipkin:

```java
@Module
  interface OtelExporterModule {

    @Provides
    @IntoSet
    static SpanProcessor bindZipkinSpanProcessor() {
      return BatchSpanProcessor.builder(ZipkinSpanExporter.builder().setEndpoint("http://localhost:9411/api/v2/spans").build()).build();
    }

  }
```

todo:

* thread context propagation, see https://docs.micrometer.io/tracing/reference/configuring.html#_context_propagation_with_micrometer_tracing
  ```java
  ContextRegistry contextRegistry = ContextRegistry.getInstance();
  contextRegistry.registerThreadLocalAccessor(new ObservationAwareSpanThreadLocalAccessor(registry, tracer));
  contextRegistry.registerThreadLocalAccessor(new ObservationAwareBaggageThreadLocalAccessor(registry, tracer));
  ```
* add system resources (otel), see https://opentelemetry.io/docs/languages/java/resources/#detecting-resources-from-common-environments:
  ```java
  Resource.getDefault()
    .merge(ContainerResource.get())
    .merge(HostResource.get())
    .merge(OsResource.get())
    .merge(ProcessResource.get())
    .merge(ProcessRuntimeResource.get())
  ```
