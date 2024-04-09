package io.lavyzon.commons.serde.polymorphism;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.exception.InvalidArgumentException;
import io.lavyzon.commons.immutable.TestImmutable;
import io.lavyzon.commons.test.BaseTest;

class PolymorphicBindingTest extends BaseTest implements TestImmutable<PolymorphicBinding> {

  @Override
  public InstanceWrapper<PolymorphicBinding> instances() {
    return new InstanceWrapper<>(
        () -> PolymorphicBinding.of("type1", Inf.class, Type1.class),
        PolymorphicBinding.of("type2", Inf.class, Type2.class)
    );
  }

  @Test
  void testInvalidBinding() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> PolymorphicBinding.of("obj", Inf.class, Object.class));
  }

  private interface Inf {}

  private class Type1 implements Inf {}

  private class Type2 implements Inf {}

}
