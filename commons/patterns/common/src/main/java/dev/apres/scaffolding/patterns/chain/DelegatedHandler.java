package dev.apres.scaffolding.patterns.chain;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.patterns.delegate.Delegated;

/**
 * The {@link DelegatedHandler} implements the delegation pattern for {@link DelegatedHandler} objects.
 *
 * @param <T> The handler result type.
 */
public class DelegatedHandler<T> extends Delegated<Handler<T>> implements Handler<T> {

  /**
   * Creates an instance of a DelegatedHandler.
   *
   * @param delegate The instance to delegate to.
   */
  protected DelegatedHandler(@Nonnull final Handler<T> delegate) {
    super(delegate);
  }

  @Nonnull
  @Override
  public T handle(@Nonnull final T request) {
    return this.delegate.handle(request);
  }

}
