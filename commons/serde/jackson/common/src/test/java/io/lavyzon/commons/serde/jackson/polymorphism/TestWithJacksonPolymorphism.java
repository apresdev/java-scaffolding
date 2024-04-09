package io.lavyzon.commons.serde.jackson.polymorphism;

import org.junit.jupiter.api.AfterEach;

import io.lavyzon.commons.test.TestRegistries;

public interface TestWithJacksonPolymorphism extends TestRegistries {

  @AfterEach
  default void afterEachJacksonPolymorphism() throws Exception {
    clearRegistry(PolymorphicTypeResolverModule.class);
  }

}
