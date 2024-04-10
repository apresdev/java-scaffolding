package dev.apres.scaffolding.concurrent;

import java.util.concurrent.Future;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;

class DoubleCheckLockReferenceTest extends BaseLazyReferenceTest<Integer> {

  private Counter counter;
  private LazyReference<Integer> reference;

  @BeforeEach
  void beforeEach() throws Exception {
    counter = new Counter();
    reference = LazyReference.reference(() -> {
      counter.increment();
      return counter.invocations();
    });
    Truth.assertThat(counter.invocations()).isEqualTo(0);
    Truth.assertThat(reference.computed()).isFalse();
  }

  @AfterEach
  void afterEach() throws Exception {
    Truth.assertThat(counter.invocations()).isEqualTo(1);
  }

  @Test
  void testSequence() throws Exception {
    loopInSequence(reference, 1);
  }

  @Test
  void testParallel() throws Exception {
    loopInParallel(reference, 1);
  }

  @Test
  void testException() throws Exception {
    reference = LazyReference.reference(() -> {
      counter.increment();
      throw new RuntimeException(ERROR);
    });
    testGetException(reference);
  }

  @Test
  void testNullValue() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> LazyReference.reference(() -> {
      counter.increment();
      return null;
    }).get());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Result of a reference cannot be null");
  }

  @Test
  void testUpdateNotComputed() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> reference.update(() -> 1));
    Truth.assertThat(reference.get()).isEqualTo(1);
  }

  @Test
  void testUpdate() throws Exception {
    Truth.assertThat(reference.get()).isEqualTo(1);
    reference.update(() -> 2);
    Truth.assertThat(reference.get()).isEqualTo(2);
  }

  @Test
  void testConcurrentGetAndUpdate() throws Exception {
    TestExecutorService executor = new TestExecutorService();
    Future<?> loop1 = executor.submit(() -> {
      for (int i = 0; i < 100; i++) {
        executor.submit(() -> reference.update(() -> 2));
      }
    });
    loop1.get();
    executor.submit(reference::get);
    Future<?> loop2 = executor.submit(() -> {
      for (int i = 0; i < 10; i++) {
        executor.submit(() -> reference.update(() -> 2));
      }
    });

    loop2.get();
    long failures = executor.shutdownAndWaitForTasks(false)
        .stream()
        .filter(r -> !r.isSuccessful())
        .count();
    // some should fail, some should work
    Truth.assertThat(failures).isAtLeast(1);
    Truth.assertThat(failures).isAtMost(109);
  }

}
