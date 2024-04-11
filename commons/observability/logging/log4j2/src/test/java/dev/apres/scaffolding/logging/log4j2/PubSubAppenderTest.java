package dev.apres.scaffolding.logging.log4j2;

import java.util.List;
import java.util.stream.Stream;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.FormattedMessage;
import org.apache.logging.log4j.message.SimpleMessage;
import org.apache.logging.log4j.util.SortedArrayStringMap;
import org.apache.logging.log4j.util.StringMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.logging.LoggingEvent;
import dev.apres.scaffolding.logging.LoggingEvents;
import dev.apres.scaffolding.logging._LoggingEvent;
import dev.apres.scaffolding.test.TestRegistries;

class PubSubAppenderTest extends BaseLog4j2ConfiguratorTest implements TestDates, TestRegistries {

  private static List<LoggingEvent> captured = Lists.newArrayList();
  private PubSubAppender appender;

  @BeforeAll
  static void beforeAll() throws Exception {
    Class.forName(PubSubAppender.class.getName());
  }

  @BeforeEach
  void beforeEach() throws Exception {
    LoggingEvents.PUBLISHER.get().register(captured::add);
    appender = PubSubAppender.newBuilder()
        .setName("pubsub")
        .build();
    captured.clear();
  }

  @AfterEach
  void afterEach() throws Exception {
    getField(LoggingEvents.PUBLISHER.get(), List.class).clear();
  }

  @ParameterizedTest
  @MethodSource("levels")
  void testAppend(Level log4j2Level, org.slf4j.event.Level slf4jLevel) throws Exception {
    StringMap context = new SortedArrayStringMap();
    context.putValue("c1", "v1");
    context.putValue("c2", "v2");
    appender.append(Log4jLogEvent.newBuilder()
                        .setTimeMillis(EPOCH_MS)
                        .setLoggerName("logger")
                        .setLevel(log4j2Level)
                        .setMessage(new FormattedMessage("msg: {}", "arg"))
                        .setThreadName("main")
                        .setContextData(context)
                        .build());
    Truth.assertThat(captured).hasSize(1);
    LoggingEvent event = captured.get(0);
    Truth.assertThat(event.time()).isEqualTo(MOCK_ZDT);
    Truth.assertThat(event.logger()).isEqualTo("logger");
    Truth.assertThat(event.level()).isEqualTo(slf4jLevel);
    Truth.assertThat(event.message()).isEqualTo("msg: arg");
    Truth.assertThat(event.thread()).isEqualTo("main");
    Truth.assertThat(event.context()).containsExactly("c1", "v1", "c2", "v2");
    Truth.assertThat(event.thrown()).isNull();
  }

  @Test
  void testAppendNoSubscribers() throws Exception {
    afterEach();
    MockedStatic<_LoggingEvent> event = staticMock(_LoggingEvent.class);
    appender.append(Log4jLogEvent.newBuilder()
                        .setTimeMillis(EPOCH_MS)
                        .setLoggerName("logger")
                        .setLevel(Level.TRACE)
                        .setMessage(new FormattedMessage("msg: {}", "arg"))
                        .setThreadName("main")
                        .build());
    event.verify(_LoggingEvent::builder, never());
    Truth.assertThat(captured).isEmpty();
  }

  @Test
  void testAppendWithThrowable() throws Exception {
    appender.append(Log4jLogEvent.newBuilder()
                        .setTimeMillis(EPOCH_MS)
                        .setLoggerName("logger")
                        .setLevel(Level.ERROR)
                        .setMessage(new SimpleMessage("error"))
                        .setThreadName("main")
                        .setThrown(new Exception("error"))
                        .build());
    Truth.assertThat(captured).hasSize(1);
    LoggingEvent event = captured.get(0);
    Truth.assertThat(event.time()).isEqualTo(MOCK_ZDT);
    Truth.assertThat(event.logger()).isEqualTo("logger");
    Truth.assertThat(event.level()).isEqualTo(org.slf4j.event.Level.ERROR);
    Truth.assertThat(event.message()).isEqualTo("error");
    Truth.assertThat(event.thread()).isEqualTo("main");
    Truth.assertThat(event.context()).isEmpty();
    Truth.assertThat(event.thrown()).startsWith("""
                                                java.lang.Exception: error
                                                  at dev.apres.scaffolding.logging.log4j2.PubSubAppenderTest.testAppend""");
  }

  private static Stream<Arguments> levels() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(Level.ALL, org.slf4j.event.Level.TRACE))
        .add(Arguments.of(Level.TRACE, org.slf4j.event.Level.TRACE))
        .add(Arguments.of(Level.DEBUG, org.slf4j.event.Level.DEBUG))
        .add(Arguments.of(Level.INFO, org.slf4j.event.Level.INFO))
        .add(Arguments.of(Level.WARN, org.slf4j.event.Level.WARN))
        .add(Arguments.of(Level.ERROR, org.slf4j.event.Level.ERROR))
        .add(Arguments.of(Level.FATAL, org.slf4j.event.Level.ERROR))
        .add(Arguments.of(Level.OFF, org.slf4j.event.Level.ERROR))
        .build();
  }

}
