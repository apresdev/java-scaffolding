package dev.apres.scaffolding.app.cli;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import org.slf4j.event.Level;
import picocli.CommandLine;
import picocli.CommandLine.IExecutionExceptionHandler;
import picocli.CommandLine.IFactory;

import dev.apres.scaffolding.log.LogAwareSingleton;

@Singleton
/* default */ class PicocliExecutor extends LogAwareSingleton implements CliExecutor {

  private static final char NEW_LINE = '\n';
  private static final char CARRIAGE_RETURN = '\r';

  private final IFactory factory;
  private final IExecutionExceptionHandler executionExceptionHandler;

  @Inject
  /* default */ PicocliExecutor(IFactory factory, IExecutionExceptionHandler executionExceptionHandler) {
    super();
    this.factory = factory;
    this.executionExceptionHandler = executionExceptionHandler;
  }

  @Override
  public int run(@Nonnull Class<? extends CliCommand> command, String... args) {
    return new CommandLine(command, factory)
        .setOut(new LogPrintWriter(Level.INFO))
        .setErr(new LogPrintWriter(Level.ERROR))
        .setExecutionExceptionHandler(executionExceptionHandler)
        .execute(args);
  }

  /* default */ class LogWriter extends Writer {

    private final Level level;
    private boolean closed;

    /* default */ LogWriter(Level level) {
      super();
      this.level = level;
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
      assertNotClosed();
      // remote EOL chars
      int length = len;
      while (length > 0 && (cbuf[length - 1] == NEW_LINE || cbuf[length - 1] == CARRIAGE_RETURN)) {
        length--;
      }
      if (length > 0) {
        String message = String.copyValueOf(cbuf, off, length);
        log().atLevel(level).log(message);
      }
    }

    @Override
    public void flush() throws IOException {
      assertNotClosed();
    }

    @Override
    public void close() {
      closed = true;
    }

    private void assertNotClosed() throws IOException {
      if (closed) {
        throw new IOException("Writer already closed");
      }
    }

  }

  private class LogPrintWriter extends PrintWriter {

    /* default */ LogPrintWriter(Level level) {
      super(new LogWriter(level));
    }

  }

}
