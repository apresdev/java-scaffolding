package dev.apres.scaffolding.rule;

import java.util.List;
import javax.annotation.Nonnull;

/**
 * A rule engine is used to delegate decision-making to a collection of rules that represent the business logic of the system.
 *
 * @param <F> The type of facts the rule engine can evaluate.
 * @param <D> The type of decisions the rule engine can produce.
 */
public interface RuleEngine<F extends Facts, D extends Decision> {

  /**
   * Invokes the rule engine.
   *
   * <p>The rule engine should return a list of decisions, given a set of facts.  The order of the decisions is determined by the order of the
   * rules that were executed.
   *
   * @param facts The working memory elements representing the facts to be evaluated.
   * @return The list of decisions produces by the rules that matched the given facts.
   */
  @Nonnull
  List<D> execute(@Nonnull F facts);

  /**
   * Provides an empty rule engine.
   *
   * <p>Provides a rule engine that does not make any decisions.
   *
   * @param <F> The type of facts the rule engine can evaluate.
   * @param <D> The type of decisions the rule engine can produce.
   * @return The rule engine that does not make any decisions.
   */
  static <F extends Facts, D extends Decision> RuleEngine<F, D> empty() {
    return facts -> List.of();
  }

}
