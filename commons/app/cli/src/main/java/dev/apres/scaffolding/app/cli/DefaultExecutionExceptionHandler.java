package dev.apres.scaffolding.app.cli;

import javax.inject.Inject;
import javax.inject.Singleton;

import picocli.CommandLine;
import picocli.CommandLine.IExecutionExceptionHandler;
import picocli.CommandLine.ParseResult;

import dev.apres.scaffolding.log.LogAwareSingleton;

@Singleton
/* default */ class DefaultExecutionExceptionHandler extends LogAwareSingleton implements IExecutionExceptionHandler {

  private static final int COMMAND_ERROR = -127;

  @Inject
  /* default */ DefaultExecutionExceptionHandler() {
    super();
  }

  @Override
  public int handleExecutionException(Exception ex, CommandLine commandLine, ParseResult parseResult) {
    log().error("Error running command '{}'", commandLine.getCommandName(), ex);
    return COMMAND_ERROR;
  }

}
