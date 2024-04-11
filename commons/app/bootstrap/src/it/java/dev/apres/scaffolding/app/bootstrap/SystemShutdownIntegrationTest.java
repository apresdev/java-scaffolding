package dev.apres.scaffolding.app.bootstrap;

import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class SystemShutdownIntegrationTest extends BaseTest {

  private SystemShutdown shutdown;
  private AtomicInteger code;

  @BeforeEach
  void beforeEach() throws Exception {
    code = new AtomicInteger();
    shutdown = new SystemShutdown(code::set);
  }

  @Test
  void testShutdown() throws Exception {
    shutdown.shutdown(1);
    Truth.assertThat(code.get()).isEqualTo(1);
  }

  @Test
  void testShutdownMultipleTimes() throws Exception {
    shutdown.shutdown(1);
    Truth.assertThat(code.get()).isEqualTo(1);
    shutdown.shutdown(2);
    Truth.assertThat(code.get()).isEqualTo(1);
    shutdown.shutdown(3);
    Truth.assertThat(code.get()).isEqualTo(1);
  }

}
