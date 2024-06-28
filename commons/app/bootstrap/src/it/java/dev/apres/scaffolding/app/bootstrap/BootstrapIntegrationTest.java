package dev.apres.scaffolding.app.bootstrap;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import dagger.Binds;
import dagger.Component;
import dagger.Module;
import dagger.multibindings.IntoSet;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.app.bootstrap.BootstrapModule.DefaultVersionModule;
import dev.apres.scaffolding.app.bootstrap.BootstrapModule.NoConfigModule;
import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.log.Logs;
import dev.apres.scaffolding.logging.LoggingEvent;
import dev.apres.scaffolding.logging.LoggingEvents;
import dev.apres.scaffolding.logging.log4j2.Log4j2Module;
import dev.apres.scaffolding.logging.log4j2.PubSubAppender;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.test.TestHelper;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Resources;

class BootstrapIntegrationTest implements TestHelper, TestWithJacksonPolymorphism {

  private static final List<Class<? extends Initializable>> INITIALIZED = Lists.newArrayList();
  private static final Logger JUL_LOGGER = Logger.getLogger("test");
  private static AtomicBoolean init1;
  private static AtomicBoolean init2;

  @BeforeAll
  static void beforeAll() throws Exception {
    System.setProperty("log4j.configurationFile", "test_log4j2.yaml");
    System.setProperty("ast.config", "bootstrap-config.yaml");
  }

  @BeforeEach
  void beforeEach() throws Exception {
    init1 = new AtomicBoolean();
    init2 = new AtomicBoolean();
    INITIALIZED.clear();
  }

  @AfterEach
  void afterEach() throws Exception {
    System.clearProperty("jul_level");
    System.clearProperty("root_level");
    setField(getField(Resources.class, LazyReference.class), boolean.class, true);
    getField(Resources.class, AtomicBoolean.class).set(false);
  }

  @AfterAll
  static void afterAll() throws Exception {
    System.clearProperty("log4j.configurationFile");
    System.clearProperty("ast.config");
  }

  @Test
  void testBootstrap() throws Exception {
    bootstrap();
    Truth.assertThat(julLog()).containsExactly("finest", "finer", "fine", "config", "info", "warning", "severe");
  }

  @Test
  void testBootstrapJulLevel() throws Exception {
    System.setProperty("jul_level", "warning");
    bootstrap();
    Truth.assertThat(julLog()).containsExactly("warning", "severe");
  }

  @Test
  void testBootstrapRootLevel() throws Exception {
    System.setProperty("root_level", "info");
    bootstrap();
    Truth.assertThat(julLog()).containsExactly("config", "info", "warning", "severe");
  }

  @Test
  void testLoggerLevels() throws Exception {
    bootstrap();
    org.slf4j.Logger logger1 = Logs.get("dev.apres.test1");
    Truth.assertThat(logger1.isTraceEnabled()).isFalse();
    Truth.assertThat(logger1.isDebugEnabled()).isTrue();

    org.slf4j.Logger logger2 = Logs.get("dev.apres.test2");
    Truth.assertThat(logger2.isWarnEnabled()).isFalse();
    Truth.assertThat(logger2.isErrorEnabled()).isTrue();

    org.slf4j.Logger logger3 = Logs.get("dev.apres.test3");
    Truth.assertThat(logger3.isTraceEnabled()).isTrue();
  }

  @Test
  void testBootstrapNoRootLevel() throws Exception {
    System.setProperty("root_level", "");
    bootstrap();
    org.slf4j.Logger logger = Logs.get("any");
    Truth.assertThat(logger.isTraceEnabled()).isTrue();
  }

  private void bootstrap() throws Exception {
    TestComponent component = Bootstrap.start(DaggerBootstrapIntegrationTest_TestComponent::create);
    Truth.assertThat(component).isNotNull();
    Truth.assertThat(component.shutdown()).isNotNull();
    Truth.assertThat(init1.get()).isTrue();
    Truth.assertThat(init2.get()).isTrue();
    Truth.assertThat(INITIALIZED).containsExactly(MyInitializable2.class, MyInitializable1.class).inOrder();

    MeterRegistry meterRegistry = component.monitoringManager().registry();
    List<Meter> meters = meterRegistry.getMeters();
    Truth.assertThat(meters).isNotEmpty();
    Truth.assertThat(meterRegistry.get("ast.info").meters()).hasSize(1);

    Class.forName(PubSubAppender.class.getName());
  }

  private List<String> julLog() {
    List<LoggingEvent> logs = Lists.newArrayList();
    LoggingEvents.PUBLISHER.get().register(logs::add);
    JUL_LOGGER.finest("finest");
    JUL_LOGGER.finer("finer");
    JUL_LOGGER.fine("fine");
    JUL_LOGGER.config("config");
    JUL_LOGGER.info("info");
    JUL_LOGGER.warning("warning");
    JUL_LOGGER.severe("severe");
    // flush async logs
    ((LoggerContext) LogManager.getContext(false)).stop();
    return Loop.map(logs, LoggingEvent::message);
  }

  @Module(includes = { BootstrapModule.class, NoConfigModule.class, Log4j2Module.class, DefaultVersionModule.class })
  interface TestModule {

    @Binds
    @IntoSet
    Initializable bindInit1(MyInitializable1 initializable1);

    @Binds
    @IntoSet
    Initializable bindInit2(MyInitializable2 initializable2);

  }

  @Singleton
  @Component(modules = TestModule.class)
  interface TestComponent extends BootstrapComponent {}

  static class MyInitializable1 implements Initializable {

    @Inject
    MyInitializable1() {
      super();
    }

    @Override
    public void init() {
      INITIALIZED.add(getClass());
      init1.set(true);
    }

  }

  static class MyInitializable2 implements Initializable {

    @Inject
    MyInitializable2() {
      super();
    }

    @Override
    public void init() {
      INITIALIZED.add(getClass());
      init2.set(true);
    }

    @Override
    public int order() {
      return Sortable.before(0);
    }

  }

}
