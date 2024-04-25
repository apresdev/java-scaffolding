package dev.apres.scaffolding.app.bootstrap;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;

import dev.apres.scaffolding.test.TestMockito;

public interface TestSystemShutdown extends TestMockito {

  AtomicReference<Shutdown> SHUTDOWN_MOCK = new AtomicReference<>();

  @BeforeEach
  default void beforeEachSystemShutdown() throws Exception {
    constructionMock(SystemShutdown.class, (instance, ctx) -> {
      SHUTDOWN_MOCK.set(instance);
    });
  }

}
