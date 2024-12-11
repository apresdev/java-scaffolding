package dev.apres.scaffolding.rule.algorithm;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.util.Check;

/**
 * A pessimistic decision combining algorithm for {@link AccessControlDecision}.
 *
 * <p>Will return a {@link Effect#Deny} unless there is at least one decision and all decisions are {@link Effect#Allow}.
 */
/* default */ class PessimisticAccessCombiningAlgorithm<D extends AccessControlDecision> implements DecisionCombiningAlgorithm<D> {

  @Nonnull
  private final Supplier<D> deny;

  @Nonnull
  private final Supplier<D> allow;

  /* default */ PessimisticAccessCombiningAlgorithm(@Nonnull final Supplier<D> deny, @Nonnull final Supplier<D> allow) {

    Check.that(Effect.Deny.equals(deny.get().effect()))
        .otherwise(() -> SimpleMessage.of("deny supplier must produce a deny effect"));

    Check.that(Effect.Allow.equals(allow.get().effect()))
        .otherwise(() -> SimpleMessage.of("deny supplier must produce a deny effect"));

    this.deny = deny;
    this.allow = allow;
  }

  @Override
  public @Nonnull List<D> handle(@Nonnull final List<D> decisions) {
    Check.notNull(decisions, "decisions");

    if (decisions.isEmpty()) {
      return List.of(deny.get());
    }

    for (final var decision : decisions) {
      if (Effect.Deny.equals(decision.effect())) {
        return List.of(decision);
      }
    }

    // There is at least one decision and no decision
    return List.of(allow.get());
  }

}
