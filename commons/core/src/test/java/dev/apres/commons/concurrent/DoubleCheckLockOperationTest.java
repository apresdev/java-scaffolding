package dev.apres.scaffolding.concurrent;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;

class DoubleCheckLockOperationTest extends BaseLazyReferenceTest<Null> {

  private Counter counter;
  private LazyReference<Null> reference;

  @BeforeEach
  void beforeEach() throws Exception {
    counter = new Counter();
    reference = LazyReference.operation(counter::increment);
    Truth.assertThat(counter.invocations()).isEqualTo(0);
    Truth.assertThat(reference.computed()).isFalse();
  }

  @AfterEach
  void afterEach() throws Exception {
    Truth.assertThat(counter.invocations()).isEqualTo(1);
  }

  @Test
  void testSequence() throws Exception {
    loopInSequence(reference, Null.INSTANCE);
  }

  @Test
  void testParallel() throws Exception {
    loopInParallel(reference, Null.INSTANCE);
  }

  @Test
  void testException() throws Exception {
    reference = LazyReference.operation(() -> {
      counter.increment();
      throw new RuntimeException(ERROR);
    });
    testGetException(reference);
  }

}
