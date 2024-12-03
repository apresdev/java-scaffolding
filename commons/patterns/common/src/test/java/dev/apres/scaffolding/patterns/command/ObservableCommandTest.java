package dev.apres.scaffolding.patterns.command;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.TimeUnit;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class ObservableCommandTest extends BaseTest {

  MeterRegistry meterRegistry;

  @BeforeEach
  void setUp() {
    meterRegistry = new SimpleMeterRegistry();
  }

  @Test
  void testSuccess() {
    final var timer = meterRegistry.timer("requests");
    final var counter = meterRegistry.counter("requests.failures");

    final Command<Void> delegate = mock(Command.class);
    final var harness = new ObservableCommand<>(delegate, timer, counter);

    harness.invoke();

    verify(delegate, times(1).description("should invoke the delegate")).invoke();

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

  @Test
  void testFailure() {
    final var timer = meterRegistry.timer("requests");
    final var counter = meterRegistry.counter("requests.failures");

    final Command<Void> delegate = mock(Command.class);
    doThrow(RuntimeException.class).when(delegate).invoke();

    final var harness = new ObservableCommand<>(delegate, timer, counter);

    assertThrows(
        RuntimeException.class,
        harness::invoke,
        "should throw a runtime exception"
    );

    verify(delegate, times(1).description("should invoke the delegate")).invoke();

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
