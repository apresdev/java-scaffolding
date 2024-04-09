package dev.apres.scaffolding.app.cli;

import java.util.Map;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;
import picocli.CommandLine.IFactory;

@Module
public interface CliModule {

  @Multibinds
  Map<Class<?>, CliCommand> multiBindCliCommands();

  @Binds
  IFactory bindPicocliCommandFactory(PicocliCommandFactory factory);

  @Binds
  CliExecutor bindPicocliExecutor(PicocliExecutor executor);

}
