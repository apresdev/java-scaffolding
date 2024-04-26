package dev.apres.scaffolding.process;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.common.collect.ImmutableList;
import com.google.re2j.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.io.TempPath;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

public class ForkedProcess implements Runnable {

  private static final Logger LOG = LoggerFactory.getLogger(ForkedProcess.class);

  private static final Pattern NON_ALPHA_NUMERIC = Pattern.compile("[^a-zA-Z0-9_]");
  private static final List<String> DEFAULT_COMMAND = List.of("bash", "-l", "-c");

  private final String name;
  private final Path workingDirectory;
  private final List<String> command;
  private final boolean redirectOutput;
  private final boolean deleteWorkingDirectory;

  public ForkedProcess(String command) {
    this(command, TempPath.createTmpDir("forked"), command(command), true, true);
  }

  public ForkedProcess(String name, Path workingDirectory, String command) {
    this(name, workingDirectory, command, true);
  }

  public ForkedProcess(String name, Path workingDirectory, String command, boolean redirectOutput) {
    this(name, workingDirectory, command(command), redirectOutput);
  }

  public ForkedProcess(String name, Path workingDirectory, List<String> command, boolean redirectOutput) {
    this(name, workingDirectory, command, redirectOutput, false);
  }

  private ForkedProcess(String name, Path workingDirectory, List<String> command, boolean redirectOutput, boolean deleteWorkingDirectory) {
    super();
    this.name = name;
    this.workingDirectory = workingDirectory;
    this.command = command;
    this.redirectOutput = redirectOutput;
    this.deleteWorkingDirectory = deleteWorkingDirectory;
  }

  @Override
  public void run() {
    LOG.trace("Forking {}", command);
    ProcessBuilder builder = new ProcessBuilder(command)
        .directory(workingDirectory.toFile());
    Path log = workingDirectory.resolve(NON_ALPHA_NUMERIC.matcher(name).replaceAll("_") + ".log");
    if (redirectOutput) {
      builder.redirectErrorStream(true)
          .redirectOutput(Redirect.to(log.toFile()));
    }
    try {
      Process process = builder.start();
      int res = process.waitFor();
      Check.that(res == 0)
          .otherwise(() -> SimpleMessage.of("Error running {}: {}", command, readLog(log)), ProcessException::new);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (IOException e) {
      throw new ProcessException(SimpleMessage.of("Error running {}", command), e);
    } finally {
      if (deleteWorkingDirectory) {
        TempPath.deleteTmpDir(workingDirectory);
      }
    }
  }

  private String readLog(Path log) {
    if (Files.exists(log)) {
      try {
        return IoSuppliers.input(log).readAsString();
      } catch (IOException e) {
        return Messages.format("Error reading command output log file", e);
      }
    }
    return "";
  }

  private static List<String> command(String command) {
    return ImmutableList.<String>builder().addAll(DEFAULT_COMMAND).add(command).build();
  }

}
