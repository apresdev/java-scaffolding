package dev.apres.scaffolding;

import javax.annotation.Nullable;

/**
 * Placeholder for a {@code null} value when {@code null} is not allowed.
 *
 * <p>In general {@code null} values should be avoided, and APIs should use {@link javax.annotation.Nonnull} annotations to indicate that they
 * don't accept or return {@code null} values. This greatly simplifies client code. However, there are cases where the client may need to work around
 * an API where there truly is no value to return. For instance an API may access a {@link java.util.concurrent.Callable} to execute an operation
 * asynchronously and return the computed value. One might want to use that API, but simply to execute code that doesn't return a value, in the form
 * of a {@link Runnable}. The API can be used by providing a {@code Callable<Void>} which would return null:
 * <pre>
 *   Callable&lt;Void&gt; callable = () -> {
 *     runnable.run();
 *     return null;
 *   }
 * </pre>
 *
 * <p>If the API checks for the nullability of the result, it might throw an exception, when in this case, a {@code null} value is acceptable.
 * Instead, it could be declared as:
 * <pre>
 *   Callable&lt;Null&gt; callable = () -> {
 *     runnable.run();
 *     return Null.INSTANCE;
 *   }
 * </pre>
 */
public final class Null {

  public static final Null INSTANCE = new Null();

  private Null() {
    super();
  }

  @Override
  public String toString() {
    return "null";
  }

  /**
   * Checks if a value is {@code null} or is {@link #INSTANCE}.
   *
   * @param value the value to test
   * @return {@code true} if the value is null or this placeholder, {@code false} otherwise.
   */
  public static boolean isNull(@Nullable Object value) {
    return value == null || value == INSTANCE;
  }

  /**
   * Checks if a value is not {@code null} or {@link #INSTANCE}.
   *
   * @param value the value to test
   * @return {@code false} if the value is null or this placeholder, {@code true} otherwise.
   */
  public static boolean isNotNull(@Nullable Object value) {
    return !isNull(value);
  }

}
