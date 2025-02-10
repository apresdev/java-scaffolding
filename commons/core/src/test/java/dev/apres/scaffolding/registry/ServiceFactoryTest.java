package dev.apres.scaffolding.registry;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.Dependency;
import dev.apres.scaffolding.lifecycle.DependencyRegistry;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.test.BaseTest;

class ServiceFactoryTest extends BaseTest {

  private TestFactory factory;
  @Mock
  private DependencyRegistry dependencyRegistry;

  @BeforeEach
  void beforeEach() throws Exception {
    factory = new TestFactory();
    factory.configure(dependencyRegistry);
  }

  @Test
  void testFactory() throws Exception {
    TestService service1 = factory.get("service1");
    Truth.assertThat(service1.name()).isEqualTo("service1");
    Truth.assertThat(factory.get("service1")).isSameInstanceAs(service1);

    TestService service2 = factory.get("service2");
    Truth.assertThat(service2.name()).isEqualTo("service2");
    Truth.assertThat(factory.get("service2")).isSameInstanceAs(service2);
  }

  @Test
  void testInitializableService() throws Exception {
    TestService service = factory.get("init");
    Truth.assertThat(service).isInstanceOf(TestInitializableService.class);
    Truth.assertThat(((TestInitializableService) service).initialized).isTrue();
  }

  @Test
  void testDependency() throws Exception {
    TestService service = factory.get("dep");
    Truth.assertThat(service).isInstanceOf(TestDependency.class);
    verify(dependencyRegistry).register((TestDependency) service);
  }

  private static class TestFactory extends ServiceFactory<String, TestService> {

    public TestFactory() {
      super("test");
    }

    @Nonnull
    @Override
    protected TestService build(@Nonnull String key) {
      if ("init".equals(key)) {
        return new TestInitializableService(key);
      }
      if ("dep".equals(key)) {
        return new TestDependency(key);
      }
      return new TestService(key);
    }

  }

  private static class TestService extends LogAwareSingleton {

    private final String name;

    /* default */ TestService(String name) {
      super();
      this.name = name;
    }

    /* default */ String name() {
      return name;
    }

  }

  private static class TestInitializableService extends TestService implements Initializable {

    private boolean initialized;

    /* default */ TestInitializableService(String name) {
      super(name);
    }

    @Override
    public void init() {
      initialized = true;
    }

  }

  private static class TestDependency extends TestService implements Dependency {

    /* default */ TestDependency(String name) {
      super(name);
    }

    @Override
    public Status check() {
      return new Status(getClass(), name(), true);
    }

  }

}
