package io.lavyzon.commons.serde;

import java.util.List;

import io.lavyzon.commons.immutable.TestImmutable;
import io.lavyzon.commons.test.BaseTest;
import io.lavyzon.commons.type.TypeWrapper;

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
