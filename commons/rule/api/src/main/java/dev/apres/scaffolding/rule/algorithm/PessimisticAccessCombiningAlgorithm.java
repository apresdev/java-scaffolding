package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.AccessControlDecisions;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.util.Check;

/**
 * A pessimistic decision combining algorithm for {@link AccessControlDecision}.
 *
 * <p>Will return a {@link Effect#Deny} unless there is at least one decision and all decisions are {@link Effect#Allow}.
 */
/* default */ class PessimisticAccessCombiningAlgorithm implements DecisionCombiningAlgorithm<AccessControlDecision> {

  @Override
  public @Nonnull List<AccessControlDecision> combine(@Nonnull final List<AccessControlDecision> decisions) {
    Check.notNull(decisions, "decisions");

    if (decisions.isEmpty()) {
      return List.of(AccessControlDecisions.deny());
    }

    for (final var decision : decisions) {
      if (Effect.Deny.equals(decision.effect())) {
        return List.of(decision);
      }
    }

    // There is at least one decision and no decision
    return List.of(AccessControlDecisions.allow());
  }

}
