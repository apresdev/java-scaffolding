package dev.apres.scaffolding.patterns.command;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.patterns.delegate.Delegated;

/**
 * The {@link DelegatedCommand} implements the delegation pattern for {@link Command} objects.
 *
 * @param <T> The command result type.
 */
public class DelegatedCommand<T> extends Delegated<Command<T>> implements Command<T> {

  /**
   * Creates a new instance of a DelegatedCommand.
   *
   * @param delegate The delegate.
   */
  protected DelegatedCommand(@Nonnull final Command<T> delegate) {
    super(delegate);
  }

  @Override
  public T invoke() {
    // Invoke the delegate.
    return this.delegate.invoke();
  }

}
