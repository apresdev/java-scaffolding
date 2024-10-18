package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.util.Check;

/**
 * A SieveCombiningAlgorithm combines a subset of decisions in a list.
 *
 * <p>The algorithm accepts: a {@code sieveClass} which it used to declare the types of decisions that should be combined, and a {@code delegate}
 * decision combining algorithm that should combine the sieved decisions.
 *
 * <p>All decisions that are not of the {@code sieveClass} will remain in the list, in their relative order.
 *
 * @param <T> The base decision type.
 * @param <S> The sieved decision type.
 */
/* default */ class SieveCombiningAlgorithm<T extends Decision, S extends T> implements DecisionCombiningAlgorithm<T> {

  /**
   * The class to group and sieve decisions by.
   */
  @VisibleForTesting
  @Nonnull
  final Class<S> sieveClass;

  /**
   * The delegate algorithm used to combine the sieved decisions.
   */
  @VisibleForTesting
  @Nonnull
  final DecisionCombiningAlgorithm<S> delegate;

  /**
   * Creates an instance of a SieveCombiningAlgorithm.
   *
   * @param sieveClass The class to group and sieve decisions by.
   * @param delegate The delegate algorithm used to combine the sieved decisions.
   */
  /* default */ SieveCombiningAlgorithm(
      @Nonnull final Class<S> sieveClass,
      @Nonnull final DecisionCombiningAlgorithm<S> delegate
  ) {

    Check.notNull(sieveClass, "sieveClass");
    Check.notNull(delegate, "delegate");

    this.sieveClass = sieveClass;
    this.delegate = delegate;
  }

  @Override
  public @Nonnull List<T> combine(@Nonnull final List<T> decisions) {
    Check.notNull(decisions, "decisions");

    final var preList = Lists.<T>newArrayList();
    final var sieveList = Lists.<S>newArrayList();
    final var postList = Lists.<T>newArrayList();

    for (final var decision : decisions) {
      if (sieveClass.isAssignableFrom(decision.getClass())) {
        sieveList.add(sieveClass.cast(decision));
      } else {
        if (sieveList.isEmpty()) {
          preList.add(decision);
        } else {
          postList.add(decision);
        }
      }
    }

    preList.addAll(delegate.combine(sieveList));
    preList.addAll(postList);

    return List.copyOf(preList);
  }

}
