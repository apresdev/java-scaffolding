package dev.apres.scaffolding.util;

import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.InvalidArgumentException;

/**
 * Used to return non-null default values for nullable values.
 */
public final class Default {

  /**
   * Hides the constructor of this utility class.
   */
  private Default() {
    throw new AssertionError();
  }

  /**
   * Returns a {@link Nonnull} value from a given {@link Nullable} value, using the supplied {@code other} if the {@code value} is {@code null}.
   *
   * @param value The value to default if null.
   * @param other The default value when null.
   * @param <T> The value type.
   * @return the given {@code value} if and only if it is not {@code null}, otherwise it returns {@code other}.
   */
  @Nonnull
  public static <T> T as(@Nullable final T value, @Nonnull final T other) {
    Check.notNull(other, "other");
    if (null == value) {
      return other;
    }

    return value;
  }

  /**
   * Returns a {@link Nonnull} value from a given {@link Nullable} value, using the supplied {@code other} if the {@code value} is {@code null}.
   *
   * @param value The value to default if null.
   * @param supplier The supplier of the default value when null.
   * @param <T> The value type.
   * @return the given {@code value} if and only if it is not {@code null}, otherwise it returns {@code other}.
   */
  @Nonnull
  public static <T> T as(@Nullable final T value, @Nonnull final Supplier<T> supplier) {
    Check.notNull(supplier, "supplier");
    if (null == value) {
      final var result = supplier.get();
      if (null == result) {
        throw new InvalidArgumentException("supplier must provide non-null value");
      }
      return result;
    }

    return value;
  }

}
