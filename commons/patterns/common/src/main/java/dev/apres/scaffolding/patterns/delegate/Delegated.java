package dev.apres.scaffolding.patterns.delegate;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.util.Check;

/**
 * The Delegated class provides a base implementation for the delegation design pattern.  It stores the delegate as a protected member and allows
 * subclasses to implement the delegation logic.
 *
 * @param <T> The delegated type.
 */
public class Delegated<T> {

  /**
   * The instance to delegate to.
   */
  @Nonnull
  protected final T delegate;

  /**
   * Creates an instance of a Delegate.
   *
   * @param delegate The instance to delegate to.
   */
  protected Delegated(@Nonnull final T delegate) {
    Check.notNull(delegate, "delegate");
    this.delegate = delegate;
  }

}
