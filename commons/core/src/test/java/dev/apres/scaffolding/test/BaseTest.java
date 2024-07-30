package dev.apres.scaffolding.test;

import java.util.function.Supplier;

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

  @SuppressWarnings("unchecked")
  void configureStructuredLogging() {
    when(logger.atTrace()).thenReturn(logEventBuilder);
    when(logger.atDebug()).thenReturn(logEventBuilder);
    when(logger.atInfo()).thenReturn(logEventBuilder);
    when(logger.atWarn()).thenReturn(logEventBuilder);
    when(logger.atError()).thenReturn(logEventBuilder);

    when(logEventBuilder.setCause(any(Throwable.class))).thenReturn(logEventBuilder);
    when(logEventBuilder.addMarker(any(Marker.class))).thenReturn(logEventBuilder);
    when(logEventBuilder.addArgument(any(Supplier.class))).thenReturn(logEventBuilder);
    when(logEventBuilder.addArgument(any(Object.class))).thenReturn(logEventBuilder);
    when(logEventBuilder.setMessage(any(Supplier.class))).thenReturn(logEventBuilder);
    when(logEventBuilder.setMessage(anyString())).thenReturn(logEventBuilder);
    when(logEventBuilder.addKeyValue(anyString(), any(Supplier.class))).thenReturn(logEventBuilder);
    when(logEventBuilder.addKeyValue(anyString(), any(Object.class))).thenReturn(logEventBuilder);
  }

}
