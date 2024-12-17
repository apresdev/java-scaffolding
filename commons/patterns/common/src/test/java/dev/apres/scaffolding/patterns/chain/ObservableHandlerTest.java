package dev.apres.scaffolding.patterns.chain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.TimeUnit;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.test.BaseTest;

class ObservableHandlerTest extends BaseTest {

  MeterRegistry meterRegistry;

  @BeforeEach
  void setUp() {
    meterRegistry = new SimpleMeterRegistry();
  }

  @SuppressWarnings("unchecked")
  @Test
  void testSuccess() {
    final var timer = meterRegistry.timer("requests");
    final var counter = meterRegistry.counter("requests.failures");
    final var logger = LoggerFactory.getLogger(ObservableHandlerTest.class);

    final Handler<String> delegate = mock(Handler.class);
    final var harness = new ObservableHandler<>(delegate, timer, counter, logger);

    harness.handle("test");

    verify(delegate, times(1).description("should invoke the delegate")).handle(eq("test"));

    Truth.assertWithMessage("should count the command invocation, regardless of success or failure")
        .that(timer.count())
        .isEqualTo(1);

    Truth.assertWithMessage("should time the command invocation time, regardless of success or failure")
        .that(timer.mean(TimeUnit.NANOSECONDS))
        .isGreaterThan(0);

    Truth.assertWithMessage("should not increment failure counter on success")
        .that(counter.count())
        .isEqualTo(0);
  }

  @SuppressWarnings("unchecked")
  @Test
  void testFailure() {
    final var timer = meterRegistry.timer("requests");
    final var counter = meterRegistry.counter("requests.failures");
    final var logger = LoggerFactory.getLogger(ObservableHandlerTest.class);

    final Handler<String> delegate = mock(Handler.class);
    doThrow(RuntimeException.class).when(delegate).handle(any());

    final var harness = new ObservableHandler<>(delegate, timer, counter, logger);

    assertThrows(
        RuntimeException.class,
        () -> harness.handle("test"),
        "should throw a runtime exception"
    );

    verify(delegate, times(1).description("should invoke the delegate")).handle(eq("test"));

    Truth.assertWithMessage("should count the command invocation, regardless of success or failure")
        .that(timer.count())
        .isEqualTo(1);

    Truth.assertWithMessage("should time the command invocation time, regardless of success or failure")
        .that(timer.mean(TimeUnit.NANOSECONDS))
        .isGreaterThan(0);

    Truth.assertWithMessage("should increment failure counter on any runtime exception")
        .that(counter.count())
        .isEqualTo(1);
  }

}
