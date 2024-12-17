package dev.apres.scaffolding.patterns.chain;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;

import dev.apres.scaffolding.patterns.command.ObservableCommand;
import dev.apres.scaffolding.util.Check;

/**
 * A utility class for working with chain of responsibility handlers.
 */
public final class Handlers {

  /** Hide the constructor of this utility class. */
  private Handlers() {
    throw new AssertionError();
  }

  /**
   * Creates a new chain-of-responsibility handler.
   *
   * @param handlers The ordered list of handlers to call as part of the chain of responsibility.
   * @param <T> The request type.
   * @return The chain handler.
   */
  @SafeVarargs
  public static <T> Handler<T> chain(@Nonnull final Handler<T>... handlers) {
    return Handlers.chain(Arrays.asList(handlers));
  }

  /**
   * Creates a new chain-of-responsibility handler.
   *
   * @param handlers The ordered stream of handlers to call as part of the chain of responsibility.
   * @param <T> The request type.
   * @return The chain handler.
   */
  public static <T> Handler<T> chain(@Nonnull final Stream<Handler<T>> handlers) {
    Check.notNull(handlers, "handlers");

    return Handlers.chain(handlers.toList());
  }

  /**
   * Creates a new chain-of-responsibility handler.
   *
   * @param handlers The ordered list of handlers to call as part of the chain of responsibility.
   * @param <T> The request type.
   * @return The chain handler.
   */
  @SuppressWarnings("unchecked")
  public static <T> Handler<T> chain(@Nonnull final List<Handler<T>> handlers) {
    return new ChainOfResponsibility<>(handlers);
  }

  /**
   * Creates a new chain-of-responsibility handler.
   *
   * @param handlers The ordered list of handlers to call as part of the chain of responsibility.
   * @param <T> The request type.
   * @return The chain handler.
   */
  public static <T> Handler<T> chain(@Nonnull final Iterable<Handler<T>> handlers) {
    return chain(StreamSupport.stream(handlers.spliterator(), false));
  }

  /**
   * Wraps a handler in an {@link ObservableHandler}.
   *
   * @param handler The handler to wrap as an {@link ObservableCommand}.
   * @param invocationTimer The invocation timer, used to track invocation counts and duration.
   * @param failureCounter The failure counter, used to track invocation failures.
   * @param <T> The handler's result type.
   * @return A new {@link ObservableHandler}.
   */
  public static <T> Handler<T> observe(
      @Nonnull final Handler<T> handler,
      @Nonnull final Timer invocationTimer,
      @Nonnull final Counter failureCounter,
      @Nonnull final Logger logger
  ) {
    return new ObservableHandler<>(handler, invocationTimer, failureCounter, logger);
  }

}
