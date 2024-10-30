package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.access.Effect;

/**
 * A DecisionCombiningAlgorithm is used to combine two or more, potentially ambiguous, decisions.
 *
 * <p>For example, the algorithm can define the strategy when one rule indicates that a resources is {@link Effect#Allow} and another
 * indicates that a resources is {@link Effect#Deny}.  A pessimistic algorithm may state that {@link Effect#Deny} always takes precedence.  An
 * optimistic decision may state that {@link Effect#Allow}.
 *
 * @param <T> The decision type.
 */
public interface DecisionCombiningAlgorithm<T extends Decision> {

  /**
   * Used to combine a collection of decisions.
   *
   * <p>This can be useful when there is ambiguity between one or more decisions.
   *
   * @param decisions The collection of decisions.
   * @return The combined decisions.
   */
  @Nonnull
  List<T> combine(@Nonnull List<T> decisions);

}
