package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.util.Check;

/**
 * A utility class used to compose decision combining algorithms.
 */
public final class DecisionCombiningAlgorithms {

  /**
   * Hide the constructor of this utility class.
   */
  private DecisionCombiningAlgorithms() {
    throw new AssertionError();
  }

  /**
   * Creates a decision combining algorithm that always uses the first decision.
   *
   * @param <T> The decision type.
   * @return a decision combining algorithm that always uses the first decision.
   */
  public static <T extends Decision> DecisionCombiningAlgorithm<T> useFirst() {
    return decisions -> {
      Check.notNull(decisions, "decisions");
      return decisions.isEmpty() ? decisions : List.of(decisions.get(0));
    };
  }

  /**
   * Creates a decision combining algorithm that always uses the last decision.
   *
   * @param <T> The decision type.
   * @return a decision combining algorithm that always uses the last decision.
   */
  public static <T extends Decision> DecisionCombiningAlgorithm<T> useLast() {
    return decisions -> {
      Check.notNull(decisions, "decisions");
      return decisions.isEmpty() ? decisions : List.of(decisions.get(decisions.size() - 1));
    };
  }

  /**
   * Creates a pessimistic decision combining algorithm for {@link AccessControlDecision}.
   *
   * <p>Will return a {@link Effect#Deny} unless there is at least one decision and all decisions are {@link Effect#Allow}.
   *
   * @return A pessimistic decision combining algorithm for {@link AccessControlDecision}.
   */
  public static DecisionCombiningAlgorithm<AccessControlDecision> pessimistic() {
    return new PessimisticAccessCombiningAlgorithm();
  }

  /**
   * Creates an optimistic decision combining algorithm for {@link AccessControlDecision}.
   *
   * <p>Will return a {@link Effect#Allow} unless there is at least one decision and all decisions are {@link Effect#Deny}.
   *
   * @return An optimistic decision combining algorithm for {@link AccessControlDecision}.
   */
  public static DecisionCombiningAlgorithm<AccessControlDecision> optimistic() {
    return new OptimisticAccessCombiningAlgorithm();
  }

  /**
   * A SieveCombiningAlgorithm combines a subset of decisions in a list.
   *
   * <p>The algorithm accepts: a {@code sieveClass} which it used to declare the types of decisions that should be combined, and a {@code delegate}
   * decision combining algorithm that should combine the sieved decisions.
   *
   * <p>All decisions that are not of the {@code sieveClass} will remain in the list, in their relative order.
   *
   * @param sieveClass The class to group and sieve decisions by.
   * @param delegate The delegate algorithm used to combine the sieved decisions.
   * @param <T> The base decision type.
   * @param <S> The sieved decision type.
   * @return A SieveCombiningAlgorithm combines a subset of decisions in a list.
   */
  public static <T extends Decision, S extends T> DecisionCombiningAlgorithm<T> sieve(
      @Nonnull final Class<S> sieveClass,
      @Nonnull final DecisionCombiningAlgorithm<S> delegate
  ) {
    return new SieveCombiningAlgorithm<>(sieveClass, delegate);
  }

  /**
   * The ChainOfResponsibilityCombiningAlgorithm decision combining algorithm wraps an ordered collection of delegate algorithms.  Each algorithm is
   * executed in order, passing the output of the previous algorithm to the next algorithm in the chain (the chain of responsibility design pattern).
   *
   * @param delegates The ordered collection of delegate algorithms.
   * @param <T> The decision type.
   * @return A ChainOfResponsibilityCombiningAlgorithm decision combining algorithm.
   */
  @SafeVarargs
  public static <T extends Decision> DecisionCombiningAlgorithm<T> chain(
      @Nonnull final DecisionCombiningAlgorithm<T>... delegates
  ) {
    return chain(List.of(delegates));
  }

  /**
   * The ChainOfResponsibilityCombiningAlgorithm decision combining algorithm wraps an ordered collection of delegate algorithms.  Each algorithm is
   * executed in order, passing the output of the previous algorithm to the next algorithm in the chain (the chain of responsibility design pattern).
   *
   * @param delegates The ordered collection of delegate algorithms.
   * @param <T> The decision type.
   * @return A ChainOfResponsibilityCombiningAlgorithm decision combining algorithm.
   */
  public static <T extends Decision> DecisionCombiningAlgorithm<T> chain(
      @Nonnull final Iterable<DecisionCombiningAlgorithm<T>> delegates
  ) {
    return new ChainOfResponsibilityCombiningAlgorithm<>(Lists.newArrayList(delegates));
  }

}
