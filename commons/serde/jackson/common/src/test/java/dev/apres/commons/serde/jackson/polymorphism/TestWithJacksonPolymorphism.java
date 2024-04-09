package dev.apres.commons.serde.jackson.polymorphism;

import org.junit.jupiter.api.AfterEach;

import dev.apres.commons.test.TestRegistries;

public interface TestWithJacksonPolymorphism extends TestRegistries {

  @AfterEach
  default void afterEachJacksonPolymorphism() throws Exception {
    clearRegistry(PolymorphicTypeResolverModule.class);
  }

}
