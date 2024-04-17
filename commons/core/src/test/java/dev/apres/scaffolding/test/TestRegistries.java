package dev.apres.scaffolding.test;

import java.util.concurrent.atomic.AtomicReference;

import dev.apres.scaffolding.registry.SingletonRegistry;

public interface TestRegistries extends TestReflection {

  static void clearRegistry(Class<?> type) throws Exception {
    SingletonRegistry<?> registry = Reflections.getField(type, SingletonRegistry.class);
    AtomicReference<?> reference = Reflections.getField(registry, AtomicReference.class);
    reference.set(null);
  }

}
