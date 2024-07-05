package dev.apres.scaffolding.concurrent;

import java.io.ByteArrayOutputStream;
import java.lang.Thread.State;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.common.truth.Truth;
import com.google.re2j.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.test.BaseTest;

class MxBeanThreadDumpTest extends BaseTest {

  private ThreadDump threadDump;
  private AtomicBoolean dumped;

  @BeforeEach
  void beforeEach() throws Exception {
    threadDump = new MxBeanThreadDump();
    dumped = new AtomicBoolean();
  }

  @Test
  void testDump() throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    threadDump.dump(baos);
    String dump = new String(baos.toByteArray(), Defaults.DEFAULT_CHARSET);

    Truth.assertThat(dump).containsMatch("\"main\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("at java.management@.*");
    Truth.assertThat(dump).containsMatch("dev.apres.scaffolding.concurrent.MxBeanThreadDump.dump\\(MxBeanThreadDump.java:[0-9]+\\)");
    Truth.assertThat(dump).containsMatch("dev.apres.scaffolding.concurrent.MxBeanThreadDumpTest.testDump\\(MxBeanThreadDumpTest.java:[0-9]+\\)");

    Truth.assertThat(dump).containsMatch("\"Reference Handler\" daemon prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("\"Finalizer\" daemon prio=[0-9]+ Id=[0-9]+ WAITING on .*");
    Truth.assertThat(dump).containsMatch("\"Signal Dispatcher\" daemon prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("\"Notification Thread\" daemon prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("\"Common-Cleaner\" daemon prio=[0-9]+ Id=[0-9]+ TIMED_WAITING on .*");
    Truth.assertThat(dump).containsMatch("\"process reaper\" daemon prio=[0-9]+ Id=[0-9]+ TIMED_WAITING on .*");
    Truth.assertThat(dump).containsMatch("\"Attach Listener\" daemon prio=[0-9]+ Id=[0-9]+ RUNNABLE");
  }

  @Test
  void testDumpByName() throws Exception {
    startThreads();
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    threadDump.dumpByName(baos, "main", "test-thread-1", "test-thread-2");
    dumped.set(true);
    String dump = new String(baos.toByteArray(), Defaults.DEFAULT_CHARSET);

    Truth.assertThat(dump).containsMatch("\"main\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("at java.management@.*");
    Truth.assertThat(dump).containsMatch("dev.apres.scaffolding.concurrent.MxBeanThreadDump.dump\\(MxBeanThreadDump.java:[0-9]+\\)");
    Truth.assertThat(dump)
        .containsMatch("dev.apres.scaffolding.concurrent.MxBeanThreadDumpTest.testDumpByName\\(MxBeanThreadDumpTest.java:[0-9]+\\)");

    Truth.assertThat(dump).containsMatch("\"test-thread-1\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");
    Truth.assertThat(dump).containsMatch("\"test-thread-2\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");

    Truth.assertThat(dump).doesNotContain("test-thread-3");
  }

  @Test
  void testDumpByPattern() throws Exception {
    startThreads();
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    threadDump.dumpByNamePattern(baos, Pattern.compile("test-thread-[0-9]+"));
    dumped.set(true);
    String dump = new String(baos.toByteArray(), Defaults.DEFAULT_CHARSET);

    Truth.assertThat(dump).containsMatch("\"test-thread-1\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");
    Truth.assertThat(dump).containsMatch("\"test-thread-2\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");
    Truth.assertThat(dump).containsMatch("\"test-thread-3\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");

    Truth.assertThat(dump).doesNotContainMatch("\"main\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
  }

  @Test
  void testDumpByState() throws Exception {
    startThreads();
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    threadDump.dumpByState(baos, State.RUNNABLE, State.TIMED_WAITING);
    dumped.set(true);
    String dump = new String(baos.toByteArray(), Defaults.DEFAULT_CHARSET);

    Truth.assertThat(dump).containsMatch("\"main\" prio=[0-9]+ Id=[0-9]+ RUNNABLE");
    Truth.assertThat(dump).containsMatch("at java.management@.*");
    Truth.assertThat(dump).containsMatch("dev.apres.scaffolding.concurrent.MxBeanThreadDump.dump\\(MxBeanThreadDump.java:[0-9]+\\)");
    Truth.assertThat(dump)
        .containsMatch("dev.apres.scaffolding.concurrent.MxBeanThreadDumpTest.testDumpByState\\(MxBeanThreadDumpTest.java:[0-9]+\\)");

    Truth.assertThat(dump).containsMatch("\"test-thread-1\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");
    Truth.assertThat(dump).containsMatch("\"test-thread-2\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");
    Truth.assertThat(dump).containsMatch("\"test-thread-3\" prio=[0-9]+ Id=[0-9]+ (TIMED_WAITING|RUNNABLE)");
  }

  private void startThreads() {
    Runnable runnable = () -> {
      while (!dumped.get()) {
        try {
          Thread.sleep(1);
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
      }
    };
    Thread t1 = new Thread(runnable, "test-thread-1");
    Thread t2 = new Thread(runnable, "test-thread-2");
    Thread t3 = new Thread(runnable, "test-thread-3");
    t1.start();
    t2.start();
    t3.start();
  }

}
