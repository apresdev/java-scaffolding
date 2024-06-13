package dev.apres.scaffolding.util;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Null;

/**
 * Utility to find the first value matching a predicate.
 */
public final class Firsts {

  private Firsts() {
    throw new AssertionError();
  }

  /**
   * Finds the first non-null value.
   */
  @SafeVarargs
  @SuppressWarnings("varargs")
  public static <T> Optional<T> nonNull(T... values) {
    return matching(v -> !Null.isNull(v), values);
  }

  /**
   * Finds the first value matching the predicate.
   */
  @SafeVarargs
  public static <T> Optional<T> matching(@Nonnull Predicate<? super T> condition, T... values) {
    for (T value : values) {
      if (condition.test(value)) {
        return Optional.of(value);
      }
    }
    return Optional.empty();
  }

}
