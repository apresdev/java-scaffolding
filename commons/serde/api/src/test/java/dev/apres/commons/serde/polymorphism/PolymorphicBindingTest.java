package dev.apres.scaffolding.serde.polymorphism;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.immutable.TestImmutable;
import dev.apres.scaffolding.test.BaseTest;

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
