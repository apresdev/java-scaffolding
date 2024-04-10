package dev.apres.scaffolding.serde;

import java.util.List;

import dev.apres.scaffolding.immutable.TestImmutable;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.TypeWrapper;

class DeserializationContextTest extends BaseTest implements TestImmutable<DeserializationContext> {

  @Override
  public InstanceWrapper<DeserializationContext> instances() {
    return new InstanceWrapper<>(
        DeserializationContext::of,
        DeserializationContext.of(TypeWrapper.of(List.class, String.class))
    );
  }

  @Override
  public Flags flags() {
    return TestImmutable.super.flags().alwaysValid();
  }

}
