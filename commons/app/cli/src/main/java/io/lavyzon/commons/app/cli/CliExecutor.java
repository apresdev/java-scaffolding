package io.lavyzon.commons.app.cli;

import javax.annotation.Nonnull;

public interface CliExecutor {

  int run(@Nonnull Class<? extends CliCommand> command, String... args);

}
