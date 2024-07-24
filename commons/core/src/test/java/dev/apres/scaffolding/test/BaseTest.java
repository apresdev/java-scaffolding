package dev.apres.scaffolding.test;

import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;

import dev.apres.scaffolding.log.Logs;

/**
 * Base test that all test should extend for consistency.
 *
 * <p>It does primarily one thing: make sure that all logs created through the {@link Logs} utility are mocked. It is very hard to property clean
 * up after a test, especially when static code is involved. If a test requires to mock a logger that has somehow already been initialized by another
 * test, where it wasn't mocked, it will be very hard, or impossible to mock it. By making sure that all loggers are mocked, we are able to verify
 * invocations on the mock when needed.
 *
 * <p>It does mean that there won't be anything actually logged, but that shouldn't be a problem for unit tests, we shouldn't need to rely on logs.
 *
 * <p>It also conveniently extends {@link Mockito}, providing direct access to some helper methods.
 */
public abstract class BaseTest extends Mockito implements TestHelper, TestMockito {

  @Mock
  protected Logger logger;
  @Mock
  protected LoggingEventBuilder logEventBuilder;
  protected MockedStatic<Logs> logs;

  @BeforeEach
  void beforeEachBaseTest() throws Exception {
    logs = staticMock(Logs.class);
    logs.when(() -> Logs.get(anyString())).thenReturn(logger);
    logs.when(() -> Logs.get(any(Class.class))).thenReturn(logger);

    configure();
  }

  @AfterEach
  void afterEachBaseTest() throws Exception {
    reset(logger);

    // Without this some of my test suites fail after the first test passes...
    // I believe the issue is that my non-singleton class gets an orphaned logger instance, which has been reset, so all dependent mock operations
    // return null.
    //
    // I'm not sure if this is the best solution here...
    configure();
  }

  void configure() {
    configureLevels();
    configureStructuredLogging();
  }

  void configureLevels() {
    when(logger.isTraceEnabled()).thenReturn(true);
    when(logger.isDebugEnabled()).thenReturn(true);
    when(logger.isInfoEnabled()).thenReturn(true);
    when(logger.isWarnEnabled()).thenReturn(true);
    when(logger.isErrorEnabled()).thenReturn(true);
    when(logger.isEnabledForLevel(any(Level.class))).thenReturn(true);
    when(logger.atLevel(any(Level.class))).thenReturn(logEventBuilder);
  }

  void configureStructuredLogging() {
    final var builder = mock(LoggingEventBuilder.class);

    when(logger.atTrace()).thenReturn(builder);
    when(logger.atDebug()).thenReturn(builder);
    when(logger.atInfo()).thenReturn(builder);
    when(logger.atWarn()).thenReturn(builder);
    when(logger.atError()).thenReturn(builder);

    when(builder.setCause(any(Throwable.class))).thenReturn(builder);
    when(builder.addMarker(any(Marker.class))).thenReturn(builder);
    when(builder.addArgument(any(Supplier.class))).thenReturn(builder);
    when(builder.addArgument(any(Object.class))).thenReturn(builder);
    when(builder.setMessage(any(Supplier.class))).thenReturn(builder);
    when(builder.setMessage(anyString())).thenReturn(builder);
    when(builder.addKeyValue(anyString(), any(Supplier.class))).thenReturn(builder);
    when(builder.addKeyValue(anyString(), any(Object.class))).thenReturn(builder);
  }

}
