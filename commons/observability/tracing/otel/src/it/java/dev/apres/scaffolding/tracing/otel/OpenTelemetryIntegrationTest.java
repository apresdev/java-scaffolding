package dev.apres.scaffolding.tracing.otel;

import java.util.Map;
import javax.inject.Singleton;

import com.google.common.collect.Maps;
import com.google.common.truth.Truth;
import dagger.Component;
import dagger.Module;
import dagger.Provides;
import io.micrometer.observation.Observation;
import io.micrometer.observation.transport.ReceiverContext;
import io.micrometer.observation.transport.SenderContext;
import io.micrometer.tracing.BaggageInScope;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.handler.TracingObservationHandler.TracingContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.slf4j.MDC;

import dev.apres.scaffolding.lifecycle.TerminatorModule;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.monitoring.MonitoringConfig;
import dev.apres.scaffolding.monitoring.MonitoringModule;
import dev.apres.scaffolding.monitoring._MonitoringConfig;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.tracing.TracingManager;
import dev.apres.scaffolding.tracing.TracingModule;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelSlf4jListenerModule;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelTracerModule;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelW3cPropagatorsModule;
import dev.apres.scaffolding.tracing.otel.OtelTracingConfig.OtelConfig;

@SuppressWarnings("try")
class OpenTelemetryIntegrationTest extends BaseTest {

  private static final String TRACE_ID = "abc123def456abc789def012abc345de";
  private static final String SPAN_ID = "a1b2c3d4e5f6a7b8";
  private static final String TRACE_PARENT = Messages.format("00-{}-{}-01", TRACE_ID, SPAN_ID);

  private static TracingManager tracingManager;
  private MockedStatic<MDC> mdc;

  @BeforeAll
  static void beforeAll() throws Exception {
    OtelComponent component = DaggerOpenTelemetryIntegrationTest_OtelComponent.create();
    tracingManager = component.tracingManager();
  }

  @BeforeEach
  void beforeEach() throws Exception {
    mdc = staticMock(MDC.class);
  }

  @Test
  void testMdc() throws Exception {
    Observation observation = Observation.start("test", tracingManager.registry());
    try (Observation.Scope scope = observation.openScope()) {
      mdc.verify(() -> MDC.put(eq("traceId"), anyString()));
      mdc.verify(() -> MDC.put(eq("spanId"), anyString()));
    } finally {
      observation.stop();
    }
    mdc.verify(() -> MDC.remove("traceId"), atLeastOnce());
    mdc.verify(() -> MDC.remove("spanId"), atLeastOnce());
  }

  @Test
  void testBaggageMdc() throws Exception {
    Tracer tracer = tracingManager.tracer();
    Span span = tracer.nextSpan().name("parent").start();
    try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
      try (BaggageInScope scope1 = tracer.createBaggageInScope("bg1", "v1")) {
        mdc.verify(() -> MDC.put("bg1", "v1"));
        try (BaggageInScope scope2 = tracer.createBaggageInScope("bg2", "v2")) {
          mdc.verify(() -> MDC.put("bg2", "v2"));
          try (BaggageInScope scope3 = tracer.createBaggageInScope("bg3", "v3")) {
            mdc.verify(() -> MDC.put("bg3", "v3"), never());
          }
        } finally {
          mdc.verify(() -> MDC.remove("bg2"), atLeastOnce());
        }
      } finally {
        mdc.verify(() -> MDC.remove("bg1"), atLeastOnce());
      }
    }
  }

  @Test
  void testW3cPropagatorSender() throws Exception {
    Map<String, String> carrier = Maps.newHashMap();
    Observation observation = Observation.start(
        "test",
        () -> {
          SenderContext<Map<String, String>> context = new SenderContext<>(Map::put);
          context.setCarrier(carrier);
          return context;
        },
        tracingManager.registry()
    );
    observation.stop();
    Truth.assertThat(carrier.get("traceparent")).isNotNull();
  }

  @Test
  void testW3cPropagatorReceiver() throws Exception {
    Map<String, String> carrier = Maps.newHashMap();
    carrier.put("traceparent", TRACE_PARENT);
    Observation observation = Observation.start(
        "test",
        () -> {
          ReceiverContext<Map<String, String>> context = new ReceiverContext<>(Map::get);
          context.setCarrier(carrier);
          return context;
        },
        tracingManager.registry()
    );
    TraceContext context = ((TracingContext) observation.getContext().get(TracingContext.class)).getSpan().context();
    Truth.assertThat(context.traceId()).isEqualTo(TRACE_ID);
    Truth.assertThat(context.parentId()).isEqualTo(SPAN_ID);
    observation.stop();
  }

  @Module
  interface ConfigModule {

    @Provides
    @Singleton
    static MonitoringConfig provideMonitoringConfig() {
      return _MonitoringConfig.builder().build();
    }

    @Provides
    @Singleton
    static OtelTracingConfig provideOtelTracingConfig() {
      return _OtelTracingConfig.builder()
          .addBaggageToMdc("bg1")
          .addBaggageToMdc("bg2")
          .build();
    }

    @Provides
    @Singleton
    static OtelConfig provideOtelConfig(OtelTracingConfig config) {
      return config.otel();
    }

  }

  @Singleton
  @Component(
      modules = {
          TerminatorModule.class,
          MonitoringModule.class,
          TracingModule.class,
          OtelModule.class,
          OtelTracerModule.class,
          OtelSlf4jListenerModule.class,
          OtelW3cPropagatorsModule.class,
          ConfigModule.class
      }
  )
  interface OtelComponent {

    TracingManager tracingManager();

  }

}
