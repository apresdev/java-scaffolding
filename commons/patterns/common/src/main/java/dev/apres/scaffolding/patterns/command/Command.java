package dev.apres.scaffolding.patterns.command;

/**
 * The base functional interface for a command in the command pattern.
 *
 * <p>A command object knows about receiver and invokes a method of the receiver. Values for parameters of the receiver method are stored in the
 * command.
 *
 * @param <T> The command's result type.
 */
@FunctionalInterface
public interface Command<T> {

  /**
   * Invokes the command.
   *
   * @return The result of the command.
   */
  T invoke();

}
