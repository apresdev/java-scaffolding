package dev.apres.scaffolding.util;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.test.TestReflection;

public interface TestResources extends TestReflection {

  @AfterEach
  default void afterEachResources() throws Exception {
    setField(getField(Resources.class, LazyReference.class), boolean.class, true);
    getField(Resources.class, AtomicBoolean.class).set(false);
  }

}
