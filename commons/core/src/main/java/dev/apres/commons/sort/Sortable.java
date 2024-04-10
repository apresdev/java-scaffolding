package dev.apres.scaffolding.sort;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;

/**
 * Denotes a class that can be sorted based on an order.
 */
public interface Sortable extends Comparable<Sortable> {

  /**
   * The order used to sort.
   */
  int order();

  @Override
  default int compareTo(Sortable other) {
    return Integer.compare(order(), other.order());
  }

  /**
   * Provides the lowest order to appear first once the elements are sorted.
   */
  static int first() {
    return Integer.MIN_VALUE;
  }

  /**
   * Provides the highest order to appear last once the elements are sorted.
   */
  static int last() {
    return Integer.MAX_VALUE;
  }

  /**
   * Provides an order that is before all the other orders provided.
   */
  static int before(int... other) {
    int min = last();
    for (int i : other) {
      if (i < min) {
        min = i;
      }
    }
    return min == first() ? min : min - 1;
  }

  /**
   * Provides an order that is after all the other orders provided.
   */
  static int after(int... other) {
    int max = first();
    for (int i : other) {
      if (i > max) {
        max = i;
      }
    }
    return max == last() ? max : max + 1;
  }

  /**
   * Sorts the elements based on their order.
   */
  @Nonnull
  static <S extends Sortable> List<S> sort(@Nonnull Iterable<? extends S> elements) {
    return Streams.stream(elements).sorted().collect(ImmutableList.toImmutableList());
  }

}
