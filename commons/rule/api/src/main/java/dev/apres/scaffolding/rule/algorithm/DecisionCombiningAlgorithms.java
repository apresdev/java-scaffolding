package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.patterns.chain.Handler;
import dev.apres.scaffolding.patterns.chain.Handlers;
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
   * @param deny A supplier of deny decisions
   * @param allow A supplier of allow decisions
   * @return A pessimistic decision combining algorithm for {@link AccessControlDecision}.
   */
  public static <D extends AccessControlDecision> DecisionCombiningAlgorithm<D> pessimistic(
      @Nonnull final Supplier<D> deny,
      @Nonnull final Supplier<D> allow
  ) {
    return new PessimisticAccessCombiningAlgorithm<>(deny, allow);
  }

  /**
   * Creates an optimistic decision combining algorithm for {@link AccessControlDecision}.
   *
   * <p>Will return a {@link Effect#Allow} unless there is at least one decision and all decisions are {@link Effect#Deny}.
   *
   * @param deny A supplier of deny decisions
   * @param allow A supplier of allow decisions
   * @return An optimistic decision combining algorithm for {@link AccessControlDecision}.
   */
  public static <D extends AccessControlDecision> DecisionCombiningAlgorithm<D> optimistic(
      @Nonnull final Supplier<D> deny,
      @Nonnull final Supplier<D> allow
  ) {
    return new OptimisticAccessCombiningAlgorithm<>(deny, allow);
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
   * A GroupByCombiningAlgorithm combines a subset of decisions in a list.
   *
   * <p>The algorithm accepts: a {@code groupBy} function which it used to declare the types of decisions that should be combined, and a {@code
   * delegate} decision combining algorithm that should combine the grouped decisions.
   *
   * <p>The order of the output decisions is as follows:
   * <ul>
   *   <li>the decisions are outputted as sequentially combined groups</li>
   *   <li>the ordering of the groups are determined by the order in which the first item of each group is encountered</li>
   * </ul>
   *
   * @param groupBy The function used to group decisions by.
   * @param combiner The function used to create the decision combining algorithm for the group.
   * @param <D> The base decision type.
   * @param <G> The type of the GroupBy clause.
   */
  public static <D extends Decision, G> DecisionCombiningAlgorithm<D> groupBy(
      @Nonnull final Function<D, G> groupBy,
      @Nonnull final Function<G, DecisionCombiningAlgorithm<D>> combiner
  ) {
    return new GroupByCombiningAlgorithm<>(groupBy, combiner);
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
      @Nonnull final Iterable<Handler<List<T>>> delegates
  ) {
    return Handlers.chain(delegates)::handle;
  }

}
