package dev.apres.scaffolding.log;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.test.BaseTest;

class LogAwareSingletonTest extends BaseTest {

  private LogAwareSingleton singleton;

  @BeforeEach
  void beforeEach() throws Exception {
    singleton = new MyLogAwareSingleton();
    logs.verify(() -> Logs.get(MyLogAwareSingleton.class));
  }

  @Test
  void testMultipleInstances() throws Exception {
    UnsupportedBranchException ex = Assertions.assertThrows(UnsupportedBranchException.class, () -> new MyLogAwareSingleton());
    Truth.assertThat(ex)
        .hasMessageThat()
        .startsWith("Trying to create an instance of class dev.apres.scaffolding.log.LogAwareSingletonTest$MyLogAwareSingleton, "
                    + "which is meant to be a singleton, but another instance has already been created at\n"
                    + "  dev.apres.scaffolding.log.LogAwareSingletonTest$MyLogAwareSingleton.<init>");
  }

  @Test
  void testTraceLog() throws Exception {
    singleton.trace("msg {}", "param");
    verify(logger, times(1)).trace("msg {}", new Object[] { "param" });
  }

  @Test
  void testTraceMessage() throws Exception {
    singleton.trace(SimpleMessage.of("msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.TRACE);
    verify(logEventBuilder, times(1)).log("msg param");
  }

  @Test
  void testDebugLog() throws Exception {
    singleton.debug("msg {}", "param");
    verify(logger, times(1)).debug("msg {}", new Object[] { "param" });
  }

  @Test
  void testDebugMessage() throws Exception {
    singleton.debug(SimpleMessage.of("msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.DEBUG);
    verify(logEventBuilder, times(1)).log("msg param");
  }

  @Test
  void testInfoLog() throws Exception {
    singleton.info("msg {}", "param");
    verify(logger, times(1)).info("msg {}", new Object[] { "param" });
  }

  @Test
  void testInfoMessage() throws Exception {
    singleton.info(SimpleMessage.of("msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.INFO);
    verify(logEventBuilder, times(1)).log("msg param");
  }

  @Test
  void testWarnLog() throws Exception {
    singleton.warn("msg {}", "param");
    verify(logger, times(1)).warn("msg {}", new Object[] { "param" });
  }

  @Test
  void testWarnMessage() throws Exception {
    singleton.warn(SimpleMessage.of("msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.WARN);
    verify(logEventBuilder, times(1)).log("msg param");
  }

  @Test
  void testErrorLog() throws Exception {
    singleton.error("msg {}", "param");
    verify(logger, times(1)).error("msg {}", new Object[] { "param" });
  }

  @Test
  void testErrorMessage() throws Exception {
    singleton.error(SimpleMessage.of("msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.ERROR);
    verify(logEventBuilder, times(1)).log("msg param");
  }

  @Test
  void testTraceMessageDisabled() throws Exception {
    when(logger.isEnabledForLevel(Level.TRACE)).thenReturn(false);
    singleton.trace(SimpleMessage.of("msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.TRACE);
    verify(logEventBuilder, never()).log(anyString(), anyList());
  }

  @Test
  void testTraceUserMessage() throws Exception {
    singleton.trace(UserMessage.of("err1", SimpleMessage.of("msg {}", "param"), "user msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.TRACE);
    verify(logEventBuilder, times(1)).log("msg param");
  }

  @Test
  void testTraceUserMessageWithNonParameterizedDetails() throws Exception {
    singleton.trace(UserMessage.of("err1", () -> "msg", "user msg {}", "param"));
    verify(logger, times(1)).isEnabledForLevel(Level.TRACE);
    verify(logEventBuilder, times(1)).log("msg");
  }

  @Test
  void testBuild() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, MyLogAwareSingleton::new);
    Assertions.assertDoesNotThrow(() -> LogAwareSingleton.build(MyLogAwareSingleton::new));
    Assertions.assertThrows(UnsupportedBranchException.class, MyLogAwareSingleton::new);
  }

  private static class MyLogAwareSingleton extends LogAwareSingleton {}

}
