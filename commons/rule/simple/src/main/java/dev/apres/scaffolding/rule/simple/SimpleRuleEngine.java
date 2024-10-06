package dev.apres.scaffolding.rule.simple;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.util.Check;

/**
 * A forward chaining rule engine is a simple rule engine that accepts an ordered collection of {@link SimpleRule}s.  The engine executes all rules in
 * their natural order then aggregates all decisions produced by the {@link SimpleRule#then(Facts)}  clauses.
 */
/* default */ class SimpleRuleEngine<F extends Facts, D extends Decision, R extends SimpleRule<F, D>> implements RuleEngine<F, D>, LogAware {

  /**
   * The logger for the class.
   */
  private static final Logger LOG = LoggerFactory.getLogger(SimpleRuleEngine.class);

  /**
   * The ordered list of rules to execute.
   */
  @VisibleForTesting
  @Nonnull
  final List<SimpleRule<F, D>> knowledgeBase;

  /**
   * Creates an instance of a ForwardChainingRuleEngine.
   *
   * @param knowledgeBase The iterable collection of rules representing the knowledge base.
   */
  /* default */ SimpleRuleEngine(@Nonnull final Iterable<R> knowledgeBase) {
    Check.notNull(knowledgeBase, "knowledgeBase");
    this.knowledgeBase = Sortable.sort(knowledgeBase);
  }

  @Nonnull
  @Override
  public List<D> execute(@Nonnull final F facts) {

    // Don't do anything if the list is empty.
    if (this.knowledgeBase.isEmpty()) {
      return List.of();
    }

    // Evaluate the rules in Sortable order, then return all decisions from all rules that fired, in the order that the rules were executed.
    final var decisions = Lists.<D>newArrayList();
    for (final var rule : this.knowledgeBase) {
      if (!rule.when(facts)) {
        continue;
      }

      decisions.addAll(onFired(rule, facts));
    }

    return decisions;
  }

  @Override
  public Logger log() {
    return LOG;
  }

  /**
   * Fired when the {@link SimpleRule#when(Facts)} clause for a rule evaluates to true.
   *
   * <p>Invokes the {@link SimpleRule#then(Facts)} clause, logs the rule fired, then returns the decisions.
   *
   * @param rule The rule that fired.
   * @param facts The facts that cause the rule to fire.
   * @return the list of decisions produced by the rule.
   */
  private List<D> onFired(
      @Nonnull final SimpleRule<F, D> rule,
      @Nonnull final F facts
  ) {

    // Extract the decisions.
    final var decisions = rule.then(facts);

    // Log that the rule fired.
    log().atTrace()
        .setMessage("rule fired")
        .addKeyValue("rule", rule.name())
        .addKeyValue("facts", facts)
        .addKeyValue("decisions", decisions)
        .log();

    // Return the decisions.
    return decisions;
  }

}
