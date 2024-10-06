package dev.apres.scaffolding.rule.simple;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.Rule;
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.util.Classes;

/**
 * A {@link SimpleRule} is a simple rule that is a {@link Predicate} that tests the supplied list of facts, returning true if the rule should fire.
 *
 * <p>The {@link SimpleRule#then} returns the collection of decisions that are produced when the rule fires.
 *
 * @param <F> The type of facts the rule can evaluate.
 * @param <D> The type of decisions the rule can produce.
 */
public interface SimpleRule<F extends Facts, D extends Decision> extends Predicate<F>, Sortable, Rule<F, D> {

  /**
   * Then when clause for the rule.
   *
   * <p>Tests the collection of facts and returns true if and only if the rule should fire.
   *
   * @param facts The working memory elements to test.
   * @return true if and only if the rule should fire.
   */
  boolean when(@Nonnull F facts);

  /**
   * The collection of decisions produced by the rule.
   *
   * @param facts The working memory elements that triggered the rule.
   * @return the collection of decisions produced by the rule.
   */
  @Nonnull
  List<D> then(@Nonnull F facts);

  /**
   * Returns the name of the rule.
   *
   * @return the name of the rule.
   */
  default String name() {
    return Classes.simpleName(this.getClass());
  }

  /**
   * Invokes the {@link SimpleRule#when(Facts)} clause.
   *
   * @param facts the input argument
   * @return the result of the {@link SimpleRule#when(Facts)} clause.
   */
  @Override
  default boolean test(final F facts) {
    return when(facts);
  }

  @Override
  default int order() {
    // Default all rules to use zero (the center of the signed-integer space).
    return 0;
  }

}
