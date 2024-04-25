package dev.apres.scaffolding.app.cli;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import picocli.CommandLine;
import picocli.CommandLine.ParseResult;

import dev.apres.scaffolding.test.BaseTest;

class DefaultExecutionExceptionHandlerTest extends BaseTest {

  @Mock
  private CommandLine commandLine;
  @Mock
  private ParseResult parseResult;

  private DefaultExecutionExceptionHandler handler;

  @BeforeEach
  void beforeEach() throws Exception {
    handler = new DefaultExecutionExceptionHandler();
  }

  @Test
  void testHandle() throws Exception {
    Exception ex = new Exception("error");
    when(commandLine.getCommandName()).thenReturn("test");
    Truth.assertThat(handler.handleExecutionException(ex, commandLine, parseResult)).isEqualTo(-127);
    verify(logger).error("Error running command '{}'", "test", ex);
  }

}
