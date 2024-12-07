package dev.apres.scaffolding.patterns.command;

import javax.annotation.Nonnull;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;

/**
 * A utility class for working with {@link Command} objects.
 */
public final class Commands {

  /**
   * Hide the constructor of this utility class.
   */
  private Commands() {
    throw new AssertionError();
  }

  /**
   * Wraps a command in an {@link ObservableCommand}.
   *
   * @param command The command to wrap as an {@link ObservableCommand}.
   * @param invocationTimer The invocation timer, used to track invocation counts and duration.
   * @param failureCounter The failure counter, used to track invocation failures.
   * @param <T> The command's result type.
   * @return A new {@link ObservableCommand}.
   */
  public static <T> Command<T> observe(
      @Nonnull final Command<T> command,
      @Nonnull final Timer invocationTimer,
      @Nonnull final Counter failureCounter
  ) {
    return new ObservableCommand<>(command, invocationTimer, failureCounter);
  }

}
