package dev.apres.scaffolding.rule;

/**
 * The base interface for a rule.
 *
 * <p>A rule represents an individual piece of business logic.  Each rule evaluates a given set of {@link Facts} and can make one or more
 * {@link Decision}s, if the rule applies to the given {@link Facts}.
 *
 * @param <F> The type of facts this rule can evaluate.
 * @param <D> The type of decisions this rule can make.
 */
public interface Rule<F extends Facts, D extends Decision> {
}
