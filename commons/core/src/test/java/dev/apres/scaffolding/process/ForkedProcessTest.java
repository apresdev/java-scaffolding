package dev.apres.scaffolding.process;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.test.BaseTest;

class ForkedProcessTest extends BaseTest {

  @TempDir
  private Path tmp;

  @Test
  void testRun() throws Exception {
    Assertions.assertDoesNotThrow(() -> new ForkedProcess("pwd").run());
  }

  @Test
  void testRunInDir() throws Exception {
    new ForkedProcess("test", tmp, "pwd").run();
    Path log = tmp.resolve("test.log");
    Truth.assertThat(Files.exists(log)).isTrue();
    Truth.assertThat(IoSuppliers.input(log).readAsString()).contains(tmp.toString());
  }

  @Test
  void testRunNoRedirect() throws Exception {
    Assertions.assertDoesNotThrow(() -> new ForkedProcess("test", tmp, "pwd", false).run());
  }

  @Test
  void testRunNoRedirectError() throws Exception {
    ProcessException ex = Assertions.assertThrows(ProcessException.class, () -> new ForkedProcess("test", tmp, "bad-command", false).run());
    Truth.assertThat(ex)
        .hasMessageThat()
        .contains("Error running [bash, -l, -c, bad-command]: ");
  }

  @Test
  void testRunBadCommand() throws Exception {
    ProcessException ex = Assertions.assertThrows(ProcessException.class, () -> new ForkedProcess("bad-command").run());
    Truth.assertThat(ex)
        .hasMessageThat()
        .contains("Error running [bash, -l, -c, bad-command]");
    Truth.assertThat(ex)
        .hasMessageThat()
        .contains("bash: line 1: bad-command: command not found");
    Truth.assertThat(ex)
        .hasCauseThat()
        .isNull();
  }

  @Test
  void testRunBadCommandReadLogError() throws Exception {
    try (InputStreamSupplier stream = mock(InputStreamSupplier.class)) {
      staticMock(IoSuppliers.class).when(() -> IoSuppliers.input(any(Path.class))).thenReturn(stream);
      when(stream.readAsString()).thenThrow(new IOException("error"));
      ProcessException ex = Assertions.assertThrows(ProcessException.class, () -> new ForkedProcess("bad-command").run());
      Truth.assertThat(ex)
          .hasMessageThat()
          .contains("Error running [bash, -l, -c, bad-command]");
      Truth.assertThat(ex)
          .hasMessageThat()
          .contains("Error reading command output log file\njava.io.IOException: error");
      Truth.assertThat(ex)
          .hasCauseThat()
          .isNull();
    }
  }

  @Test
  void testRunException() throws Exception {
    ProcessException ex = Assertions.assertThrows(ProcessException.class, () -> new ForkedProcess("cmd\u0000").run());
    Truth.assertThat(ex)
        .hasMessageThat()
        .contains("Error running [bash, -l, -c, cmd\u0000]");
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(IOException.class);
  }

  @Test
  void testInterrupted() throws Exception {
    Process process = mock(Process.class);
    constructionMock(ProcessBuilder.class, (mock, ctx) -> {
      when(mock.directory(any())).thenReturn(mock);
      when(mock.redirectErrorStream(true)).thenReturn(mock);
      when(mock.redirectOutput(any(Redirect.class))).thenReturn(mock);
      when(mock.start()).thenReturn(process);
    });
    when(process.waitFor()).thenThrow(new InterruptedException("interrupted"));
    new ForkedProcess("pwd").run();
    Truth.assertThat(Thread.currentThread().isInterrupted()).isTrue();
  }

}
