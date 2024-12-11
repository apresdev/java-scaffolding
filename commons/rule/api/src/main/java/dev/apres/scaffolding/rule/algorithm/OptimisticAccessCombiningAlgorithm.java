package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.util.Check;

/**
 * An optimistic decision combining algorithm for {@link AccessControlDecision}.
 *
 * <p>Will return a {@link Effect#Allow} unless there is at least one decision and all decisions are {@link Effect#Deny}.
 */
/* default */ class OptimisticAccessCombiningAlgorithm<D extends AccessControlDecision> implements DecisionCombiningAlgorithm<D> {

  @Nonnull
  private final Supplier<D> deny;

  @Nonnull
  private final Supplier<D> allow;

  /* default */ OptimisticAccessCombiningAlgorithm(@Nonnull final Supplier<D> deny, @Nonnull final Supplier<D> allow) {
    this.deny = deny;
    this.allow = allow;
  }

  @Override
  public @Nonnull List<D> handle(@Nonnull final List<D> decisions) {
    Check.notNull(decisions, "decisions");

    if (decisions.isEmpty()) {
      return List.of(allow.get());
    }

    for (final var decision : decisions) {
      if (Effect.Allow.equals(decision.effect())) {
        return List.of(decision);
      }
    }

    // There is at least one decision and no decision
    return List.of(deny.get());
  }

}
