package dev.apres.scaffolding.util;

import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.message.Message;

/**
 * Utility to check that exactly one value among multiple values meets a given condition.
 */
public final class OneOfs {

  private OneOfs() {
    throw new AssertionError();
  }

  @SafeVarargs
  @SuppressWarnings("varargs")
  public static <T> void nonNull(@Nonnull Supplier<? extends Message> error, T... values) {
    oneOf(error, Null::isNotNull, values);
  }

  public static <T> void isTrue(@Nonnull Supplier<? extends Message> error, Boolean... values) {
    oneOf(error, Boolean.TRUE::equals, values);
  }

  public static <T> void isFalse(@Nonnull Supplier<? extends Message> error, Boolean... values) {
    oneOf(error, Boolean.FALSE::equals, values);
  }

  @SafeVarargs
  public static <T> void oneOf(@Nonnull Supplier<? extends Message> error, @Nonnull Predicate<? super T> condition, T... values) {
    int count = 0;
    for (T value : values) {
      if (condition.test(value)) {
        count++;
      }
    }
    Check.that(count == 1).otherwise(error);
  }

}
