package dev.apres.scaffolding.rule.access;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.Decision;

/**
 * A decision that can be used to either permit or prevent access to a resource.
 */
@Model
public interface AccessControlDecision extends Decision {

  /**
   * The effect of the decision.
   *
   * <p>Either {@link Effect#Allow} to permit access or {@link Effect#Deny} to prevent access.
   *
   * @return The effect of the decision.
   */
  @Nonnull
  Effect effect();

}
