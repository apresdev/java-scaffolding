package dev.apres.scaffolding.util;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.Iterables;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Utility to help check conditions and throw exceptions when they are not met.
 */
public final class Check {

  /**
   * Must not be null message.  Used to avoid duplicate string literals.
   */
  private static final String MUST_NOT_BE_NULL = "{} must not be null";
  /**
   * Must not be empty message.  Used to avoid duplicate string literals.
   */
  private static final String MUST_NOT_BE_EMPTY = "{} must not be empty";
  /**
   * Must match pattern message.  Used to avoid duplicate string literals.
   */
  private static final String MUST_MATCH_PATTERN = "{} must match pattern {}";

  /**
   * Hide the constructor of the utility class.
   */
  private Check() {
    throw new AssertionError();
  }

  /**
   * Checks that an argument is not null.
   *
   * @param value The value to check.
   * @param name The name of the argument.
   * @param <T> The value type.
   * @throws InvalidArgumentException if the supplied value is null.
   */
  public static <T> void notNull(@Nullable T value, @Nonnull final String name) {
    Check.that(null != value)
        .otherwise(() -> SimpleMessage.of(MUST_NOT_BE_NULL, name));
  }

  /**
   * Checks that an {@link Iterable} argument is not null and is not empty.
   *
   * @param value The value to check.
   * @param name The name of the argument.
   * @param <T> The value type.
   * @throws InvalidArgumentException if the supplied value is null or an empty {@link Iterable}.
   */
  public static <T> void notEmpty(@Nullable Iterable<T> value, @Nonnull final String name) {
    Check.notNull(value, name);

    //noinspection DataFlowIssue
    Check.that(!Iterables.isEmpty(value))
        .otherwise(() -> SimpleMessage.of(MUST_NOT_BE_EMPTY, name));
  }

  /**
   * Checks that a {@link Map} argument is not null and is not empty.
   *
   * @param value The value to check.
   * @param name The name of the argument.
   * @param <K> The key type.
   * @param <V> The value type.
   * @throws InvalidArgumentException if the supplied value is null or an empty {@link Map}.
   */
  public static <K, V> void notEmpty(@Nullable Map<K, V> value, @Nonnull final String name) {
    Check.notNull(value, name);

    //noinspection DataFlowIssue
    Check.that(!value.isEmpty())
        .otherwise(() -> SimpleMessage.of(MUST_NOT_BE_EMPTY, name));
  }

  /**
   * Checks that an array argument is not null and is not empty.
   *
   * @param value The value to check.
   * @param name The name of the argument.
   * @param <T> The value type of the array items.
   * @throws InvalidArgumentException if the supplied value is null or an empty array.
   */
  public static <T> void notEmpty(@Nullable T[] value, @Nonnull final String name) {
    Check.notNull(value, name);

    //noinspection DataFlowIssue
    Check.that(value.length != 0)
        .otherwise(() -> SimpleMessage.of(MUST_NOT_BE_EMPTY, name));
  }

  /**
   * Checks that a {@link String} argument is not null and is not empty.
   *
   * @param value The value to check.
   * @param name The name of the argument.
   * @throws InvalidArgumentException if the supplied value is null or an empty {@link String}.
   */
  public static void notEmpty(@Nullable String value, @Nonnull final String name) {
    Check.notNull(value, name);

    //noinspection DataFlowIssue
    Check.that(!value.isEmpty())
        .otherwise(() -> SimpleMessage.of(MUST_NOT_BE_EMPTY, name));
  }

  /**
   * Checks that a {@link String} argument matches a given {@link Pattern}.
   *
   * @param pattern The pattern used to match the value.
   * @param value The value to check.
   * @param name The name of the argument.
   * @throws InvalidArgumentException if the supplied {@link String} is null or does not match the given {@link Pattern}.
   */
  public static void matches(@Nonnull Pattern pattern, @Nullable String value, @Nonnull final String name) {
    Check.notNull(value, name);

    //noinspection DataFlowIssue
    Check.that(pattern.matcher(value).matches())
        .otherwise(() -> SimpleMessage.of(MUST_MATCH_PATTERN, name, pattern.pattern()));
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

    private Assertion(final boolean value) {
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
    public Assertion or(final boolean test) {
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
    public Assertion and(final boolean test) {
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
    public void otherwise(@Nonnull final Supplier<? extends Message> error) {
      otherwise(error, InvalidArgumentException::new);
    }

    /**
     * The error message to use to create the exception to throw if the condition of this assertion is not met.
     *
     * @param error the error message
     * @param exception the exception constructor to use
     * @param <E> the type of the exception to throw
     */
    public <E extends RuntimeException> void otherwise(
        @Nonnull final Supplier<? extends Message> error,
        @Nonnull final Function<? super Message, E> exception
    ) {
      otherwiseThrow(() -> exception.apply(error.get()));
    }

    /**
     * The exception to throw if the condition of this assertion is not met.
     *
     * @param exception the exception
     * @param <E> the type of the exception
     */
    public <E extends RuntimeException> void otherwiseThrow(@Nonnull final Supplier<E> exception) {
      if (!value) {
        throw exception.get();
      }
    }

    /**
     * Error handler to notify when the condition of this assertion is not met.
     *
     * @param error the error message
     * @param handler the error handler
     */
    public <E extends RuntimeException> void otherwiseHandle(
        @Nonnull final Supplier<? extends Message> error,
        @Nonnull final Consumer<? super Message> handler
    ) {
      if (!value) {
        handler.accept(error.get());
      }
    }

  }

}
