package dev.apres.scaffolding.serde.jackson.polymorphism;

import org.junit.jupiter.api.AfterEach;

import dev.apres.scaffolding.test.TestRegistries;

public interface TestWithJacksonPolymorphism extends TestRegistries {

  @AfterEach
  default void afterEachJacksonPolymorphism() throws Exception {
    clearPolymorphicRegistry();
  }

  static void clearPolymorphicRegistry() throws Exception {
    TestRegistries.clearRegistry(PolymorphicTypeResolverModule.class);
  }

}
