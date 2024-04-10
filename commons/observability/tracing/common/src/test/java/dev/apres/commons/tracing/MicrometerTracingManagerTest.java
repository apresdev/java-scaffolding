package dev.apres.scaffolding.tracing;

import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import com.google.common.collect.Maps;
import com.google.common.truth.Truth;
import io.micrometer.common.KeyValue;
import io.micrometer.common.KeyValues;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.core.tck.MeterRegistryAssert;
import io.micrometer.observation.GlobalObservationConvention;
import io.micrometer.observation.Observation;
import io.micrometer.observation.Observation.Context;
import io.micrometer.observation.Observation.Event;
import io.micrometer.observation.ObservationFilter;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.observation.ObservationPredicate;
import io.micrometer.observation.transport.ReceiverContext;
import io.micrometer.observation.transport.SenderContext;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.propagation.Propagator;
import io.micrometer.tracing.test.simple.SimpleSpanBuilder;
import io.micrometer.tracing.test.simple.SimpleTracer;
import io.micrometer.tracing.test.simple.TracerAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("PMD.JUnitAssertionsShouldIncludeMessage")
class MicrometerTracingManagerTest extends BaseTest {

  @Mock
  private Propagator propagator;
  private SimpleTracer tracer;
  private MeterRegistry meterRegistry;
  private MicrometerTracingManager tracingManager;

  @BeforeEach
  void beforeEach() throws Exception {
    tracer = new SimpleTracer();
    meterRegistry = new SimpleMeterRegistry();
    tracingManager = new MicrometerTracingManager(
        Set.of(new TestObservationHandler(), TracingModule.provideMeterObservationHandler(() -> meterRegistry, tracer)),
        Set.of(new TestObservationFilter()),
        Set.of(new TestObservationConvention()),
        Set.of(new TestObservationPredicate()),
        tracer,
        propagator
    );
    Truth.assertThat(tracingManager.tracer()).isSameInstanceAs(tracer);
  }

  @Test
  void testSpan() throws Exception {
    observe("test obs");
    TracerAssert.assertThat(tracer)
        .onlySpan()
        .hasNameEqualTo("test obs")
        .hasTag("started_low", "test")
        .hasTag("event", "test event")
        .hasTag("filtered", "test")
        .hasTag("conv1", "v1")
        .hasTag("conv2", "v2");

    MeterRegistryAssert.assertThat(meterRegistry)
        .hasTimerWithNameAndTags("test obs", KeyValues.of(
            "conv1", "v1",
            "conv2", "v2",
            "started_low", "test",
            "filtered", "test",
            "error", "none",
            "event", "test event"
        ))
        .hasMeterWithNameAndTags("test obs.active", KeyValues.of(
            "conv1", "v1",
            "conv2", "v2"
        ))
        .hasMeterWithNameAndTags("test obs.test event", KeyValues.of(
            "conv1", "v1",
            "conv2", "v2",
            "started_low", "test"
        ));
  }

  @Test
  void testSpanNotTestContext() throws Exception {
    observe("test obs", Context::new);
    TracerAssert.assertThat(tracer)
        .onlySpan()
        .hasNameEqualTo("test obs")
        .hasNoTags();
  }

  @Test
  void testFilteredSpan() throws Exception {
    observe("obs");
    TracerAssert.assertThat(tracer)
        .reportedSpans()
        .isEmpty();
  }

  @Test
  void testSenderSpan() throws Exception {
    Map<String, String> carrier = Maps.newHashMap();
    observe("test obs", () -> {
      SenderContext<Map<String, String>> context = new SenderContext<>(Map::put);
      context.setCarrier(carrier);
      return context;
    });
    TracerAssert.assertThat(tracer)
        .onlySpan()
        .hasNameEqualTo("test obs");

    verify(propagator, times(1)).inject(any(TraceContext.class), same(carrier), any());
  }

  @Test
  void testReceiverSpan() throws Exception {
    Map<String, String> carrier = Maps.newHashMap();
    when(propagator.extract(same(carrier), any())).thenReturn(new SimpleSpanBuilder(tracer));
    observe("test obs", () -> {
      ReceiverContext<Map<String, String>> context = new ReceiverContext<>(Map::get);
      context.setCarrier(carrier);
      return context;
    });
    TracerAssert.assertThat(tracer)
        .onlySpan()
        .hasNameEqualTo("test obs");

    verify(propagator, times(1)).extract(same(carrier), any());
  }

  private void observe(String name) {
    observe(name, TestContext::new);
  }

  private void observe(String name, Supplier<Context> contextSupplier) {
    Observation obs = Observation.start(name, contextSupplier, tracingManager.registry());
    try (Observation.Scope scope = obs.openScope()) {
      if (!scope.isNoop()) {
        obs.event(Event.of("test event", "test context"));
      }
    } finally {
      obs.stop();
    }
  }

  private static class TestContext extends Context {}

  private static class TestObservationHandler implements ObservationHandler<TestContext> {

    @Override
    public void onStart(TestContext context) {
      context.addLowCardinalityKeyValue(KeyValue.of("started_low", "test"));
      context.addHighCardinalityKeyValue(KeyValue.of("started_high", "test"));
    }

    @Override
    public void onEvent(Event event, TestContext context) {
      context.addLowCardinalityKeyValue(KeyValue.of("event", event.getName()));
    }

    @Override
    public boolean supportsContext(Context context) {
      return context instanceof TestContext;
    }

  }

  private static class TestObservationFilter implements ObservationFilter {

    @Override
    public Context map(Context context) {
      if (context instanceof TestContext) {
        context.addLowCardinalityKeyValue(KeyValue.of("filtered", "test"));
      }
      return context;
    }

  }

  private static class TestObservationConvention implements GlobalObservationConvention<TestContext> {

    @Override
    public KeyValues getLowCardinalityKeyValues(TestContext context) {
      return KeyValues.of(
          KeyValue.of("conv1", "v1"),
          KeyValue.of("conv2", "v2")
      );
    }

    @Override
    public boolean supportsContext(Context context) {
      return context instanceof TestContext;
    }

  }

  @SuppressWarnings("PMD.JUnit4TestShouldUseTestAnnotation")
  private static class TestObservationPredicate implements ObservationPredicate {

    @Override
    public boolean test(String s, Context context) {
      return s.startsWith("test");
    }

  }

}
