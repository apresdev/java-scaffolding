package dev.apres.scaffolding.patterns.command;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.util.Check;

/**
 * The base implementation for a command object.
 *
 * @param <T> The command's result type.
 * @param <R> The receiver type.
 */
public abstract class BaseCommand<T, R> implements Command<T> {

  /**
   * The receiver.
   *
   * <p>The receiver then does the work when the execute() method in command is called.
   */
  protected final R receiver;

  /**
   * Creates an instance of a BaseCommand.
   *
   * @param receiver The receiver that does the work when the command is called.
   */
  protected BaseCommand(@Nonnull final R receiver) {

    Check.notNull(receiver, "receiver");

    this.receiver = receiver;
  }

}
