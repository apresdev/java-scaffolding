package dev.apres.scaffolding.tracing.otel;

import java.util.Set;

import com.google.common.truth.Truth;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.SpanProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelTracerModule;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelW3cPropagatorsModule;

class DefaultOpenTelemetryConfiguratorTest extends BaseTest {

  @Mock
  private Terminator terminator;
  @Mock
  private SpanProcessor processor;
  private DefaultOpenTelemetryConfigurator configurator;

  @BeforeEach
  void beforeEach() throws Exception {
    OtelTracingConfig config = _OtelTracingConfig.builder().build();
    configurator = new DefaultOpenTelemetryConfigurator(
        config.otel(),
        Set.of(processor),
        OtelModule.provideOtelPropagator(Set.of(
            OtelW3cPropagatorsModule.provideW3cPropagator(),
            OtelW3cPropagatorsModule.provideW3cBaggagePropagator()
        )),
        OtelTracerModule.provideSampler(config)
    );
    Truth.assertThat(configurator.otel()).isNotNull();
  }

  @Test
  void testTracer() throws Exception {
    Tracer tracer = configurator.otelTracer();
    Truth.assertThat(tracer).isNotNull();
    when(processor.isStartRequired()).thenReturn(true);
    when(processor.isEndRequired()).thenReturn(true);
    tracer.spanBuilder("test")
        .startSpan()
        .end();
    verify(processor).onStart(
        any(),
        argThat(span -> {
          Truth.assertThat(span.getInstrumentationScopeInfo().getName()).isEqualTo("dev.apres.tracing");
          Truth.assertThat(span.getInstrumentationScopeInfo().getVersion()).isEqualTo("local");
          Truth.assertThat(span.toSpanData().getResource().getAttribute(AttributeKey.stringKey("service.name")))
              .isEqualTo("${process}");
          Truth.assertThat(span.toSpanData().getResource().getAttribute(AttributeKey.stringKey("service.version")))
              .isEqualTo("${system.X-Build-Semver}");
          return true;
        })
    );
    verify(processor).onEnd(any());
  }

  @Test
  void testRegister() throws Exception {
    configurator.register(terminator);
    verify(terminator).register(configurator, Priority.LOW);
  }

  @Test
  void testTerminate() throws Exception {
    when(processor.shutdown()).thenReturn(CompletableResultCode.ofSuccess());
    configurator.terminate();
    verify(processor).shutdown();
  }

}
