package dev.apres.scaffolding.patterns.chain;

import javax.annotation.Nonnull;

/**
 * The main handler interface for the chain of responsibility pattern.
 *
 * @param <T> The request type.
 */
@FunctionalInterface
public interface Handler<T> {

  /**
   * Handles a given request.
   *
   * @param request The request
   * @return The handled request.
   */
  @Nonnull
  T handle(@Nonnull T request);

}
