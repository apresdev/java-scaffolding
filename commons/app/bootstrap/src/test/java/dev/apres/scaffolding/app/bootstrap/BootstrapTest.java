package dev.apres.scaffolding.app.bootstrap;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.slf4j.MDC;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.logging.LogConfig;
import dev.apres.scaffolding.logging.LogConfigurator;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;
import dev.apres.scaffolding.util.Resources;
import dev.apres.scaffolding.version.Version;

class BootstrapTest extends BaseTest implements TestUtilities {

  @Mock
  private BootstrapComponent component;
  @Mock
  private LogConfigurator logConfigurator;
  @Mock
  private AppConfig appConfig;
  @Mock
  private LogConfig logConfig;
  @Mock
  private MonitoringManager monitoringManager;
  @Mock
  private MeterRegistry meterRegistry;
  @Mock
  private Terminator terminator;
  @Mock
  private Initializable initializable;
  @Mock
  private Shutdown shutdown;

  @BeforeEach
  void beforeEach() throws Exception {
    when(component.logConfigurator()).thenReturn(logConfigurator);
    when(component.appConfig()).thenReturn(appConfig);
    when(appConfig.log()).thenReturn(logConfig);
    when(logConfig.julLevel()).thenReturn("warning");
    when(logConfig.loggers()).thenReturn(Map.of());
    when(component.monitoringManager()).thenReturn(monitoringManager);
    when(monitoringManager.registry()).thenReturn(meterRegistry);
    when(component.terminator()).thenReturn(terminator);
    when(component.shutdown()).thenReturn(shutdown);
    when(component.initializables()).thenReturn(Set.of(initializable));
    when(initializable.order()).thenReturn(0);
    when(component.version()).thenReturn(new Version("1.2.3", "45", "now", "rev"));
    when(appConfig.identifier()).thenReturn("instance1");
  }

  @Test
  void testBootstrapError() throws Exception {
    RuntimeException ex = new RuntimeException("error");
    doThrow(ex).when(initializable).init();
    Truth.assertThat(Bootstrap.start(() -> component)).isSameInstanceAs(component);
    verify(logger).error("Error bootstrapping application", ex);
    verify(shutdown).shutdown(-1);
    verifyClasspathScanClosed();
  }

  @Test
  void testRun() throws Exception {
    Bootstrap.run(() -> component, c -> 1);
    verify(shutdown).shutdown(1);

    Truth.assertThat((String) Context.get().get("version")).isEqualTo("1.2.3#45@now, revision: rev");
    Truth.assertThat((String) Context.get().get("instance")).isEqualTo("instance1");
    Truth.assertThat(MDC.get("version")).isEqualTo("1.2.3#45@now, revision: rev");
    Truth.assertThat(MDC.get("instance")).isEqualTo("instance1");
    verifyClasspathScanClosed();
  }

  @Test
  void testRunException() throws Exception {
    RuntimeException ex = new RuntimeException("error");
    Bootstrap.run(() -> component, c -> {
      throw ex;
    });
    verify(logger).error("Error running application", ex);
    verify(shutdown).shutdown(-2);
    verifyClasspathScanClosed();
  }

  private void verifyClasspathScanClosed() throws Exception {
    UnsupportedBranchException ex = Assertions.assertThrows(UnsupportedBranchException.class, () -> Resources.find("any"));
    Truth.assertThat(ex)
        .hasMessageThat()
        .startsWith("Trying to re-use a classpath scan result that has already been closed.");
    setField(getField(Resources.class, LazyReference.class), boolean.class, true);
    AtomicBoolean closed = getField(Resources.class, AtomicBoolean.class);
    Truth.assertThat(closed.get()).isTrue();
    closed.set(false);
  }

}
