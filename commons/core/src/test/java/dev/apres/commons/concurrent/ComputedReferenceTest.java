package dev.apres.scaffolding.concurrent;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.UnsupportedBranchException;

class ComputedReferenceTest extends BaseLazyReferenceTest<String> {

  private static final String VALUE = "value";
  private LazyReference<String> reference;

  @BeforeEach
  void beforeEach() throws Exception {
    reference = LazyReference.computed(VALUE);
    Truth.assertThat(reference.computed()).isTrue();
  }

  @Test
  void testSequence() throws Exception {
    loopInSequence(reference, VALUE);
  }

  @Test
  void testParallel() throws Exception {
    loopInParallel(reference, VALUE);
  }

  @Test
  void testUpdate() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> reference.update(() -> "new"));
  }

}
