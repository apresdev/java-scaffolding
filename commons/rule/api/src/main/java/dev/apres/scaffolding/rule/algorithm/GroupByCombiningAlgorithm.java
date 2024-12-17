package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import java.util.function.Function;
import javax.annotation.Nonnull;

import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Lists;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.util.Check;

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
 * @param <D> The base decision type.
 * @param <G> The type of the GroupBy clause.
 */
/* default */ class GroupByCombiningAlgorithm<D extends Decision, G> implements DecisionCombiningAlgorithm<D> {

  /**
   * The function used to group decisions by.
   */
  @Nonnull
  private final Function<G, DecisionCombiningAlgorithm<D>> combiner;
  /**
   * The function used to group decisions by.
   */
  @Nonnull
  private final Function<D, G> groupBy;

  /**
   * Creates an instance of a GroupByCombiningAlgorithm.
   *
   * @param groupBy The function used to group decisions by.
   * @param combiner The function used to create the decision combining algorithm for the group.
   */
  /* default */ GroupByCombiningAlgorithm(
      @Nonnull final Function<D, G> groupBy,
      @Nonnull final Function<G, DecisionCombiningAlgorithm<D>> combiner
  ) {

    Check.notNull(groupBy, "groupBy");
    Check.notNull(combiner, "combiner");

    this.groupBy = groupBy;
    this.combiner = combiner;
  }

  @Override
  public @Nonnull List<D> handle(@Nonnull final List<D> decisions) {
    Check.notNull(decisions, "decisions");

    final var groupings = LinkedListMultimap.<G, D>create();
    final var combined = Lists.<D>newArrayList();

    for (final var decision : decisions) {
      groupings.put(this.groupBy.apply(decision), decision);
    }

    for (var group : groupings.keySet()) {
      combined.addAll(
          this.combiner.apply(group)
              .handle(groupings.get(group))
      );
    }

    return List.copyOf(combined);
  }

}
