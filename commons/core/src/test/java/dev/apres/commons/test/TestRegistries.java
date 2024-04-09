package dev.apres.commons.test;

import java.util.concurrent.atomic.AtomicReference;

import dev.apres.commons.registry.SingletonRegistry;

public interface TestRegistries extends TestReflection {

  default void clearRegistry(Class<?> type) throws Exception {
    SingletonRegistry<?> registry = getField(type, SingletonRegistry.class);
    AtomicReference<?> reference = getField(registry, AtomicReference.class);
    reference.set(null);
  }

}
