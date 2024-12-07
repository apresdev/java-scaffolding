package dev.apres.scaffolding.patterns.command;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.util.Check;

/**
 * The invoker in the command pattern.
 *
 * <p>An invoker object knows how to execute a command, and optionally does bookkeeping about the command execution. The invoker does not know
 * anything about a concrete command, it knows only about the command interface.
 */
public interface Invoker {

  /**
   * Invokes a command.
   *
   * <p>This acts as the invoker in the Command pattern.
   *
   * @param command The command to invoke.
   * @param <T> The return type of the command.
   * @return The result of the command invocation.
   */
  default <T, C extends Command<T>> T invoke(@Nonnull final C command) {

    Check.notNull(command, "command");

    return command.invoke();

  }

}
