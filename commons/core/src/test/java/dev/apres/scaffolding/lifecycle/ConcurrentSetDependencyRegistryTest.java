package dev.apres.scaffolding.lifecycle;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class ConcurrentSetDependencyRegistryTest extends BaseTest {

  @Test
  void testRegistry() throws Exception {
    DependencyRegistry registry = new ConcurrentSetDependencyRegistry();
    Truth.assertThat(registry.dependencies()).isEmpty();
    Dependency dep1 = new Dependency1();
    Dependency dep2 = new Dependency2();
    registry.register(dep1);
    registry.register(dep2);
    Truth.assertThat(registry.dependencies()).containsExactly(dep1, dep2);
    registry.register(dep1);
    Truth.assertThat(registry.dependencies()).containsExactly(dep1, dep2);
  }

  private static class Dependency1 implements Dependency {

    @Override
    public Status check() {
      return new Status(getClass(), "dep1", true);
    }

  }

  private static class Dependency2 implements Dependency {

    @Override
    public Status check() {
      return new Status(getClass(), "dep2", false, "network error", new Exception("net error"));
    }

  }

}
