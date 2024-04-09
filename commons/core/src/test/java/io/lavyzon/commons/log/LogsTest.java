package io.lavyzon.commons.log;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.lavyzon.commons.concurrent.LazyReference;
import io.lavyzon.commons.log.Logs.FirstLogger;
import io.lavyzon.commons.message.Messages;
import io.lavyzon.commons.test.TestMockito;
import io.lavyzon.commons.test.TestReflection;
import io.lavyzon.commons.test.TestUtilities;

class LogsTest extends Mockito implements TestUtilities, TestMockito, TestReflection {

  @Mock
  private Logger logger;
  private MockedStatic<LoggerFactory> loggerFactory;

  @BeforeEach
  void beforeEach() throws Exception {
    loggerFactory = staticMock(LoggerFactory.class);
  }

  @SuppressWarnings("unchecked")
  @AfterEach
  void afterEach() throws Exception {
    setField(getField(Logs.class, LazyReference.class), boolean.class, true);
    getField(Logs.class, AtomicReference.class).set(null);
  }

  @Test
  void testGetByClass() throws Exception {
    loggerFactory.when(() -> LoggerFactory.getLogger(LogsTest.class.getName())).thenReturn(logger);
    Truth.assertThat(Logs.get(LogsTest.class)).isSameInstanceAs(logger);
    assertFirstLogger("io.lavyzon.commons.log.LogsTest", "testGetByClass");
  }

  @Test
  void testGetByName() throws Exception {
    loggerFactory.when(() -> LoggerFactory.getLogger("test")).thenReturn(logger);
    Truth.assertThat(Logs.get("test")).isSameInstanceAs(logger);
    assertFirstLogger("test", "testGetByName");
  }

  @Test
  void testGetMultiple() throws Exception {
    loggerFactory.when(() -> LoggerFactory.getLogger(anyString())).thenReturn(logger);
    Truth.assertThat(Logs.get("test1")).isSameInstanceAs(logger);
    Truth.assertThat(Logs.get("test2")).isSameInstanceAs(logger);
    Truth.assertThat(Logs.get("test3")).isSameInstanceAs(logger);
    assertFirstLogger("test1", "testGetMultiple");
  }

  private void assertFirstLogger(String name, String method) {
    Optional<FirstLogger> firstLogger = Logs.firstLogger();
    Truth.assertThat(firstLogger).isPresent();
    Truth.assertThat(firstLogger.get().name()).isEqualTo(name);
    StackTraceElement caller = firstLogger.get().relevantStack()[0];
    Truth.assertThat(caller.getClassName()).isEqualTo("io.lavyzon.commons.log.LogsTest");
    Truth.assertThat(caller.getMethodName()).isEqualTo(method);

    Truth.assertThat(firstLogger.get().toString())
        .startsWith(Messages.format("""
                                    name: '{}'
                                      at io.lavyzon.commons.log.LogsTest.{}""", name, method));
  }

}
