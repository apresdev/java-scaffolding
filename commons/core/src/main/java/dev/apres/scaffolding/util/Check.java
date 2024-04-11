package dev.apres.scaffolding.util;

import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Message;

/**
 * Utility to help check conditions and throw exceptions when they are not met.
 */
public final class Check {

  private Check() {
    throw new AssertionError();
  }

  /**
   * Creates a new assertion to test the value of the condition.
   *
   * @param test the condition to test
   * @return an assertion to control the behaviour when the condition is not met
   */
  @Nonnull
  public static Assertion that(boolean test) {
    return test ? Assertion.TRUE : Assertion.FALSE;
  }

  public static final class Assertion {

    private static final Assertion TRUE = new Assertion(true);
    private static final Assertion FALSE = new Assertion(false);

    private final boolean value;

    private Assertion(boolean value) {
      super();
      this.value = value;
    }

    /**
     * Updates the condition of this assertion by or'ing it with the current value.
     *
     * @param test the condition to 'or' with the existing value
     * @return a new assertion with the new test value
     */
    @Nonnull
    public Assertion or(boolean test) {
      if (value || test) {
        return TRUE;
      }
      return FALSE;
    }

    /**
     * Updates the condition of this assertion by and'ing it with the current value.
     *
     * @param test the condition to 'and' with the existing value
     * @return a new assertion with the new test value
     */
    @Nonnull
    public Assertion and(boolean test) {
      if (value && test) {
        return TRUE;
      }
      return FALSE;
    }

    /**
     * Error message to throw if the condition of this assertion is not met.
     *
     * <p>An {@link InvalidArgumentException} exception will be created.
     *
     * @param error the error message
     */
    public void otherwise(@Nonnull Supplier<? extends Message> error) {
      otherwise(error, InvalidArgumentException::new);
    }

    /**
     * The error message to use to create the exception to throw if the condition of this assertion is not met.
     *
     * @param error the error message
     * @param exception the exception constructor to use
     * @param <E> the type of the exception to throw
     */
    public <E extends RuntimeException> void otherwise(@Nonnull Supplier<? extends Message> error, @Nonnull Function<? super Message, E> exception) {
      otherwiseThrow(() -> exception.apply(error.get()));
    }

    /**
     * The exception to throw if the condition of this assertion is not met.
     *
     * @param exception the exception
     * @param <E> the type of the exception
     */
    public <E extends RuntimeException> void otherwiseThrow(@Nonnull Supplier<E> exception) {
      if (!value) {
        throw exception.get();
      }
    }

  }

}
