package dev.apres.scaffolding.patterns.command;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;

/**
 * An {@link ObservableCommand} is a {@link ObservableCommand} that monitors a command.  The execution time and invocation count is tracked using the
 * supplied invocation timer, and any failures are tracked using the supplied failure counter.
 *
 * @param <T> The return type of the command.
 */
public class ObservableCommand<T> extends DelegatedCommand<T> {

  /**
   * The invocation timer, used to track the number of invocations and average invocation duration.
   */
  @Nonnull
  private final Timer invocationTimer;

  /**
   * The failure counter, used to track the number of invocation failures.
   */
  @Nonnull
  private final Counter failureCounter;

  /**
   * Creates a new instance of an ObservableCommand.
   *
   * @param delegate The delegated command.
   * @param invocationTimer The invocation timer, used to track the number of invocations and average invocation duration.
   * @param failureCounter The failure counter, used to track the number of invocation failures.
   */
  public ObservableCommand(
      @Nonnull final Command<T> delegate,
      @Nonnull final Timer invocationTimer,
      @Nonnull final Counter failureCounter
  ) {
    super(delegate);
    this.invocationTimer = invocationTimer;
    this.failureCounter = failureCounter;
  }

  @SuppressWarnings({ "PMD.AvoidCatchingGenericException" })
  @Override
  public T invoke() {

    try {

      // Wrap the delegated command invocation in a timer.
      return invocationTimer
          .wrap((Supplier<T>) super::invoke)
          .get();

    } catch (final RuntimeException e) {

      // Catch any run time exceptions, update the failure count, then re-throw the exception.
      failureCounter.increment();
      throw e;

    }

  }

}
