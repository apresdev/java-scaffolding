package dev.apres.scaffolding.logging.log4j2;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.async.AsyncLogger;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.slf4j.Log4jLogger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.log.Logs;

// complete tests in Log4j2ConfiguratorLoggerIntegrationTest
// this is only testing failure cases and logic to set the config file to use
@SuppressWarnings("PMD.MoreThanOneLogger")
class Log4j2ConfiguratorTest extends BaseLog4j2ConfiguratorTest {

  @Mock
  private Logger syncLogger;
  @Mock
  private AsyncLogger asyncLogger;

  @BeforeEach
  void beforeEach() throws Exception {
    configurator = new Log4j2Configurator();
  }

  @Test
  void testBadLogger() throws Exception {
    // the logger will always be bad here, since it is mocked
    UnsupportedBranchException ex = Assertions.assertThrows(UnsupportedBranchException.class, configurator::configure);
    assertErrorMessage(ex, "class org.slf4j.Logger$MockitoMock$");
  }

  @Test
  void testLog4jDefaultLogger() throws Exception {
    logs.when(() -> Logs.get(Log4j2Configurator.class)).thenReturn(new Log4jLogger(null, syncLogger, "test"));
    UnsupportedBranchException ex = Assertions.assertThrows(UnsupportedBranchException.class, configurator::configure);
    assertErrorMessage(ex, "class org.apache.logging.log4j.core.Logger");
  }

  @Test
  void testLog4jDefaultLoggerAllowed() throws Exception {
    System.setProperty(Log4j2Configurator.ALLOW_SYNC_LOGGER, "true");
    logs.when(() -> Logs.get(Log4j2Configurator.class)).thenReturn(new Log4jLogger(null, syncLogger, "test"));
    when(syncLogger.isEnabled(Level.DEBUG, null, null)).thenReturn(true);
    configurator.configure();
    verify(syncLogger).logIfEnabled(
        eq("org.apache.logging.slf4j.Log4jLogger"),
        eq(Level.DEBUG),
        eq(null),
        argThat(argument -> {
          assertErrorMessage(argument, "class org.apache.logging.log4j.core.Logger");
          return true;
        })
    );
  }

  @Test
  void testLog4jAsyncLogger() throws Exception {
    logs.when(() -> Logs.get(Log4j2Configurator.class)).thenReturn(new Log4jLogger(null, asyncLogger, "test"));
    Assertions.assertDoesNotThrow(configurator::configure);
  }

  @Test
  void testConfigFileSpecified() throws Exception {
    System.setProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY, "test_log4j2.yaml");
    Log4j2Configurator.init();
    assertSystemProperties("test_log4j2.yaml");
  }

  @Test
  void testEmptyConfigFileName() throws Exception {
    System.setProperty(ConfigurationFactory.CONFIGURATION_FILE_PROPERTY, "");
    Log4j2Configurator.init();
    assertSystemProperties("default_log4j2.yaml");
  }

  @Test
  void testFallbackConfig() throws Exception {
    Log4j2Configurator.init();
    assertSystemProperties("default_log4j2.yaml");
  }

  @ParameterizedTest
  @MethodSource("levels")
  void testUpdateLogLevel(org.slf4j.event.Level slf4jLevel, Level log4jLevel) throws Exception {
    MockedStatic<Configurator> log4j2Configurator = staticMock(Configurator.class);
    configurator.updateLevel("test", slf4jLevel);
    log4j2Configurator.verify(() -> Configurator.setAllLevels("test", log4jLevel));
  }

  private void assertErrorMessage(UnsupportedBranchException ex, String logger) {
    assertErrorMessage(ex.getMessage(), logger);
  }

  private void assertErrorMessage(String message, String logger) {
    Truth.assertThat(message).contains("the logger instance type is '" + logger);
    Truth.assertThat(message).contains("rather than 'class org.apache.logging.log4j.core.async.AsyncLogger'");
    Truth.assertThat(message).contains("No loggers were requested through class dev.apres.scaffolding.log.Logs.");
  }

  private static Stream<Arguments> levels() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(org.slf4j.event.Level.TRACE, Level.TRACE))
        .add(Arguments.of(org.slf4j.event.Level.DEBUG, Level.DEBUG))
        .add(Arguments.of(org.slf4j.event.Level.INFO, Level.INFO))
        .add(Arguments.of(org.slf4j.event.Level.WARN, Level.WARN))
        .add(Arguments.of(org.slf4j.event.Level.ERROR, Level.ERROR))
        .build();
  }

}
