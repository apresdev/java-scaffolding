package dev.apres.scaffolding.app.cli;

import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;

import picocli.CommandLine;
import picocli.CommandLine.IFactory;

@Singleton
/* default */ class PicocliCommandFactory implements IFactory {

  private static final IFactory DEFAULT_FACTORY = CommandLine.defaultFactory();

  private final Map<Class<?>, CliCommand> commands;

  @Inject
  /* default */ PicocliCommandFactory(Map<Class<?>, CliCommand> commands) {
    super();
    this.commands = commands;
  }

  @SuppressWarnings("unchecked")
  @Override
  public <K> K create(Class<K> cls) throws Exception {
    CliCommand cmd = commands.get(cls);
    return cmd == null ? DEFAULT_FACTORY.create(cls) : (K) cmd;
  }

}
