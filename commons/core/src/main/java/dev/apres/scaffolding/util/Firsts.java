package dev.apres.scaffolding.util;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;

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
   * Finds the first non-null value.
   */
  public static <T> Optional<T> nonNull(Iterable<? extends T> values) {
    return matching(v -> !Null.isNull(v), values);
  }

  /**
   * Finds the first value matching the predicate.
   */
  @SafeVarargs
  @SuppressWarnings("varargs")
  public static <T> Optional<T> matching(@Nonnull Predicate<? super T> condition, T... values) {
    return matching(condition, Lists.newArrayList(values));
  }

  /**
   * Finds the first value matching the predicate.
   */
  public static <T> Optional<T> matching(@Nonnull Predicate<? super T> condition, Iterable<? extends T> values) {
    for (T value : values) {
      if (condition.test(value)) {
        return Optional.of(value);
      }
    }
    return Optional.empty();
  }

}
