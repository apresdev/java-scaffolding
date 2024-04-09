package dev.apres.scaffolding.concurrent;

import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;

import dev.apres.scaffolding.test.BaseTest;

abstract class BaseLazyReferenceTest<T> extends BaseTest {

  private static final int ITERATIONS = 123;
  static final String ERROR = "error";

  void loopInSequence(LazyReference<T> reference, T expectedValue) throws Exception {
    for (int i = 0; i < ITERATIONS; i++) {
      Truth.assertThat(reference.get()).isEqualTo(expectedValue);
    }
    Truth.assertThat(reference.computed()).isTrue();
  }

  void loopInParallel(LazyReference<T> reference, T expectedValue) throws Exception {
    TestExecutorService executor = new TestExecutorService();
    for (int i = 0; i < ITERATIONS; i++) {
      executor.submit(reference::get);
    }
    executor.shutdownAndWaitForTasks().forEach(result -> {
      Truth.assertThat(result.isSuccessful()).isTrue();
      Truth.assertThat(result.result()).isEqualTo(expectedValue);
    });
    Truth.assertThat(reference.computed()).isTrue();
  }

  void testGetException(LazyReference<T> reference) throws Exception {
    for (int i = 0; i < ITERATIONS; i++) {
      Truth.assertThat(Assertions.assertThrows(RuntimeException.class, reference::get))
          .hasMessageThat()
          .isEqualTo(ERROR);
    }
    Truth.assertThat(reference.computed()).isFalse();
  }

  static class Counter {

    private final AtomicInteger invocations = new AtomicInteger();

    void increment() {
      invocations.incrementAndGet();
    }

    int invocations() {
      return invocations.get();
    }

  }

}
