package dev.apres.scaffolding.rule.simple;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.RuleEngine;

/**
 * A provider that compiles a simple rule engine given a collection of simple rules as a knowledge base.
 */
public interface SimpleRuleEngineProvider {

  /**
   * Provides a rule engine based on a collection of SimpleRules.
   *
   * @param knowledgeBase The knowledge base of simple rules.
   * @param <F> The type of facts.
   * @param <D> The type of decisions.
   * @param <R> The type of simple rules.
   * @return The compiled rule engine.
   */
  @Nonnull
  <F extends Facts, D extends Decision, R extends SimpleRule<F, D>> RuleEngine<F, D> provide(@Nonnull Iterable<R> knowledgeBase);

}
