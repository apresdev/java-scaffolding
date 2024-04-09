package dev.apres.scaffolding.range;

import java.util.Comparator;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.Flags;

/**
 * A range of values from a lower bound (inclusive or exclusive) to an upper bound (inclusive or exclusive).
 */
public interface Range<T> {

  enum Inclusion {
    LOWER, UPPER
  }

  /**
   * The lower bound.
   */
  @Nonnull
  T lowerBound();

  /**
   * The upper bound.
   */
  @Nonnull
  T upperBound();

  /**
   * The inclusion flags.
   */
  @Nonnull
  Flags<Inclusion> inclusions();

  /**
   * The comparator to use to compare values and determine if a value is within the range or not.
   */
  @Nonnull
  Comparator<T> comparator();

  /**
   * Checks whether a value is within this range or not.
   */
  default boolean contains(@Nonnull T value) {
    int comparison = comparator().compare(lowerBound(), value);
    if (comparison > 0 || comparison == 0 && !inclusions().has(Inclusion.LOWER)) {
      return false;
    }
    comparison = comparator().compare(upperBound(), value);
    return comparison > 0 || comparison == 0 && inclusions().has(Inclusion.UPPER);
  }

}
