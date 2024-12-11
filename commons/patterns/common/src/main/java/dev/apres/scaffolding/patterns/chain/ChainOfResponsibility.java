package dev.apres.scaffolding.patterns.chain;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.util.Check;

/**
 * The main concrete Handler that invokes the chain of handlers.
 *
 * <p>The Chain of Responsibility design pattern is a behavioral design pattern that allows an object to pass a request along a chain of handlers.
 * Each handler in the chain decides either to process the request or to pass it along the chain to the next handler.
 *
 * @param <T> The request type.
 */
public class ChainOfResponsibility<T> implements Handler<T> {

  /**
   * The ordered list of handlers to invoke.
   */
  @Nonnull
  private final List<Handler<T>> handlers;

  /**
   * Creates an instance of a ChainOfResponsibility handler.
   *
   * @param handlers The ordered list of handlers to invoke.
   */
  /* default */  ChainOfResponsibility(@Nonnull final List<Handler<T>> handlers) {
    Check.notNull(handlers, "handlers");
    this.handlers = handlers;
  }

  @Nonnull
  @Override
  public T handle(@Nonnull final T request) {
    Check.notNull(request, "request");

    var response = request;
    for (var handler : handlers) {
      response = handler.handle(response);
    }

    return response;
  }

}
