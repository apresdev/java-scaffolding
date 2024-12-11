package dev.apres.scaffolding.patterns.chain;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;

import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.util.Check;

/**
 * An {@link ObservableHandler} is a {@link ObservableHandler} that monitors a command.  The execution time and invocation count is tracked using the
 * supplied invocation timer, and any failures are tracked using the supplied failure counter.
 *
 * @param <T> The return type of the command.
 */
@SuppressWarnings({ "PMD.ProperLogger" })
public class ObservableHandler<T> extends DelegatedHandler<T> implements LogAware {

  /**
   * The invocation timer, used to track the number of invocations and average invocation duration.
   */
  @Nonnull
  private final Logger logger;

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
   * Creates a new instance of an ObservableHandler.
   *
   * @param delegate The delegated handler.
   * @param invocationTimer The invocation timer, used to track the number of invocations and average invocation duration.
   * @param failureCounter The failure counter, used to track the number of invocation failures.
   * @param logger The logger for the class.
   */
  /* default */ ObservableHandler(
      @Nonnull final Handler<T> delegate,
      @Nonnull final Timer invocationTimer,
      @Nonnull final Counter failureCounter,
      @Nonnull final Logger logger
  ) {
    super(delegate);

    Check.notNull(invocationTimer, "invocationTimer");
    Check.notNull(failureCounter, "failureCounter");

    this.logger = logger;
    this.invocationTimer = invocationTimer;
    this.failureCounter = failureCounter;
  }

  @Nonnull
  @SuppressWarnings({ "PMD.AvoidCatchingGenericException" })
  @Override
  public T handle(@Nonnull final T request) {

    try {

      // Wrap the delegated command invocation in a timer.
      return invocationTimer
          .wrap((Supplier<T>) () -> super.handle(request))
          .get();

    } catch (final RuntimeException e) {

      this.log().atError().setMessage("failed to handle request").setCause(e).log();

      // Catch any run time exceptions, update the failure count, then re-throw the exception.
      failureCounter.increment();
      throw e;

    }

  }

  @Override
  public Logger log() {
    return this.logger;
  }

}
