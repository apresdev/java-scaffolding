package dev.apres.commons.serde;

import java.util.List;

import dev.apres.commons.immutable.TestImmutable;
import dev.apres.commons.test.BaseTest;
import dev.apres.commons.type.TypeWrapper;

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
