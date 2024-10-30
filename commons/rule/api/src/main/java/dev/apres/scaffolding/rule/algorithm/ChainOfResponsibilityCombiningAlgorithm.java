package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.annotations.VisibleForTesting;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.util.Check;

/**
 * The ChainOfResponsibilityCombiningAlgorithm decision combining algorithm wraps an ordered collection of delegate algorithms.  Each algorithm is
 * executed in order, passing the output of the previous algorithm to the next algorithm in the chain (the chain of responsibility design pattern).
 *
 * @param <T> The decision type.
 */
/* default */ class ChainOfResponsibilityCombiningAlgorithm<T extends Decision> implements DecisionCombiningAlgorithm<T> {

  /**
   * The ordered collection of delegate algorithms.
   */
  @VisibleForTesting
  @Nonnull
  final List<DecisionCombiningAlgorithm<T>> delegates;

  /**
   * Creates an instance of a ChainOfResponsibilityCombiningAlgorithm.
   *
   * @param delegates The ordered collection of delegate algorithms.
   */
  /* default */ ChainOfResponsibilityCombiningAlgorithm(@Nonnull final List<DecisionCombiningAlgorithm<T>> delegates) {
    Check.notNull(delegates, "delegates");
    this.delegates = List.copyOf(delegates);
  }

  @Override
  public @Nonnull List<T> combine(@Nonnull final List<T> decisions) {
    Check.notNull(decisions, "decisions");

    var result = decisions;

    for (final var delegate : delegates) {
      result = delegate.combine(result);
    }

    return result;
  }

}
