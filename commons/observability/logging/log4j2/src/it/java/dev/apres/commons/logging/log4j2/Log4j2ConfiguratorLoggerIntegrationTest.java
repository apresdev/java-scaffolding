package dev.apres.scaffolding.logging.log4j2;

import java.util.List;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LifeCycle.State;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.ToppologicalSortTerminator_Factory;
import dev.apres.scaffolding.logging.LoggingEvent;
import dev.apres.scaffolding.logging.LoggingEvents;

class Log4j2ConfiguratorLoggerIntegrationTest {

  private static Terminator terminator;
  private static Log4j2Configurator configurator;
  private static LoggerContext context;

  private static List<LoggingEvent> captured = Lists.newArrayList();

  private TestLogger logger1;
  private TestLogger logger2;

  @BeforeAll
  static void beforeAll() throws Exception {
    System.setProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY, "test_log4j2.yaml");
    configurator = new Log4j2Configurator();
    terminator = ToppologicalSortTerminator_Factory.newInstance();
    configurator.register(terminator);
    LoggingEvents.PUBLISHER.get().register(event -> captured.add(event));
    context = (LoggerContext) LogManager.getContext(false);
  }

  @BeforeEach
  void beforeEach() throws Exception {
    logger1 = new TestLogger1();
    logger2 = new TestLogger2();
    configurator.updateLevel("dev.apres", Level.TRACE);
    configurator.updateLevel(TestLogger1.class, Level.TRACE);
    configurator.updateRootLevel(Level.TRACE);
  }

  @AfterAll
  static void afterAll() throws Exception {
    terminator.run();
    Truth.assertThat(context.getState()).isEqualTo(State.STOPPED);
    Truth.assertThat(captured).isNotEmpty();
  }

  @Test
  void testConfigure() throws Exception {
    Assertions.assertDoesNotThrow(configurator::configure);
    Truth.assertThat(((LoggerContext) LogManager.getContext()).getState()).isEqualTo(State.STARTED);
  }

  @Test
  void testUpdateLevel() throws Exception {
    Truth.assertThat(logger1.logger().isTraceEnabled()).isTrue();
    Truth.assertThat(logger2.logger().isTraceEnabled()).isTrue();
    Truth.assertThat(com.other.Test.LOG.isTraceEnabled()).isTrue();

    configurator.updateLevel("dev.apres", Level.ERROR);
    Truth.assertThat(logger1.logger().isWarnEnabled()).isFalse();
    Truth.assertThat(logger2.logger().isWarnEnabled()).isFalse();
    Truth.assertThat(logger1.logger().isErrorEnabled()).isTrue();
    Truth.assertThat(logger2.logger().isErrorEnabled()).isTrue();
    Truth.assertThat(com.other.Test.LOG.isTraceEnabled()).isTrue();
  }

  @Test
  void testUpdateClassLoggerLevel() throws Exception {
    Truth.assertThat(logger1.logger().isTraceEnabled()).isTrue();
    Truth.assertThat(logger2.logger().isTraceEnabled()).isTrue();

    configurator.updateLevel(TestLogger1.class.getName(), Level.ERROR);
    Truth.assertThat(logger1.logger().isWarnEnabled()).isFalse();
    Truth.assertThat(logger2.logger().isWarnEnabled()).isTrue();
    Truth.assertThat(logger1.logger().isErrorEnabled()).isTrue();
    Truth.assertThat(logger2.logger().isErrorEnabled()).isTrue();
  }

  @Test
  void testUpdateRootLevel() throws Exception {
    Truth.assertThat(logger1.logger().isTraceEnabled()).isTrue();
    Truth.assertThat(logger2.logger().isTraceEnabled()).isTrue();

    configurator.updateRootLevel(Level.ERROR);
    Truth.assertThat(logger1.logger().isTraceEnabled()).isTrue(); // has its own config
    Truth.assertThat(logger2.logger().isTraceEnabled()).isTrue(); // inherits dev.apres
    Truth.assertThat(com.other.Test.LOG.isWarnEnabled()).isFalse();
    Truth.assertThat(logger2.logger().isErrorEnabled()).isTrue();
    Truth.assertThat(com.other.Test.LOG.isErrorEnabled()).isTrue();
  }

  private abstract static class TestLogger {

    abstract Logger logger();

  }

  private static class TestLogger1 extends TestLogger {

    private static final Logger LOG = LoggerFactory.getLogger(TestLogger1.class);

    @Override
    Logger logger() {
      return LOG;
    }

  }

  private static class TestLogger2 extends TestLogger {

    private static final Logger LOG = LoggerFactory.getLogger(TestLogger2.class);

    @Override
    Logger logger() {
      return LOG;
    }

  }

}
