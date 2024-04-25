package dev.apres.scaffolding.app.cli;

import java.io.IOException;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;
import picocli.CommandLine.Command;
import picocli.CommandLine.IExecutionExceptionHandler;
import picocli.CommandLine.IFactory;
import picocli.CommandLine.Option;

import dev.apres.scaffolding.app.cli.PicocliExecutor.LogWriter;
import dev.apres.scaffolding.test.BaseTest;

class PicocliExecutorTest extends BaseTest {

  @Mock
  private IFactory factory;
  @Mock
  private LoggingEventBuilder loggingEventBuilder;
  @Mock
  private IExecutionExceptionHandler executionExceptionHandler;
  private PicocliExecutor executor;
  private String option;

  @SuppressWarnings("PMD.NullAssignment")
  @BeforeEach
  void beforeEach() throws Exception {
    executor = new PicocliExecutor(factory, executionExceptionHandler);
    option = null;
    when(logger.atLevel(any())).thenReturn(loggingEventBuilder);
  }

  @Test
  void testRun() throws Exception {
    when(factory.create(TestCommand.class)).thenReturn(new TestCommand());
    Truth.assertThat(executor.run(TestCommand.class, "-o", "opt")).isEqualTo(0);
    Truth.assertThat(option).isEqualTo("opt");
  }

  @Test
  void testRunWithExitCode() throws Exception {
    when(factory.create(ReturnCommand.class)).thenReturn(new ReturnCommand());
    Truth.assertThat(executor.run(ReturnCommand.class, "-o", "opt")).isEqualTo(2);
    Truth.assertThat(option).isEqualTo("opt");
  }

  @Test
  void testRunAndFail() throws Exception {
    when(factory.create(FailCommand.class)).thenReturn(new FailCommand());
    when(executionExceptionHandler.handleExecutionException(any(), any(), any())).thenReturn(-1);
    Truth.assertThat(executor.run(FailCommand.class)).isEqualTo(-1);
  }

  @Test
  void testRunBadArgs() throws Exception {
    when(factory.create(TestCommand.class)).thenReturn(new TestCommand());
    Truth.assertThat(executor.run(TestCommand.class, "--bad")).isEqualTo(2);
    verify(logger, times(2)).atLevel(Level.ERROR);
    verify(loggingEventBuilder).log("Unknown option: '--bad'");
    verify(loggingEventBuilder).log("""
                                    Usage: <main class> [-o=<opt>]
                                      -o=<opt>\
                                    """);
  }

  @Test
  void testClosedLogWriter() throws Exception {
    LogWriter logWriter = executor.new LogWriter(Level.ERROR);
    logWriter.close();
    Assertions.assertThrows(IOException.class, () -> logWriter.write('a'));
  }

  @Command
  private class TestCommand implements RunnableCliCommand {

    @Option(names = "-o")
    private String opt;

    @Override
    public void run() {
      option = opt;
    }

  }

  @Command
  private class ReturnCommand implements CallableCliCommand {

    @Option(names = "-o")
    private String opt;

    @Override
    public Integer call() {
      option = opt;
      return 2;
    }

  }

  @Command
  private class FailCommand implements RunnableCliCommand {

    @Override
    public void run() {
      throw new RuntimeException("error");
    }

  }

}
