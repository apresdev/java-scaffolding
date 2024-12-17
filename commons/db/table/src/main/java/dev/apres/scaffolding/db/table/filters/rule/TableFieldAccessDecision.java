package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.Effect;

@Model
public interface TableFieldAccessDecision extends AccessControlDecision {

  /**
   * The dot-notation path to the field the decision pertains to.
   *
   * @return The dot-notation path to the field the decision pertains to.
   */
  @Nonnull
  String field();

  /**
   * Creates a Deny decision on a given field.
   *
   * @param field The path to the field to deny access to.
   * @return the decision.
   */
  static TableFieldAccessDecision deny(@Nonnull final String field) {
    return _TableFieldAccessDecision.builder()
        .field(field)
        .effect(Effect.Deny)
        .build();
  }

  /**
   * Creates a Deny decision on a given field.
   *
   * @param field The path to the field to deny access to.
   * @return the decision.
   */
  static TableFieldAccessDecision allow(@Nonnull final String field) {
    return _TableFieldAccessDecision.builder()
        .field(field)
        .effect(Effect.Allow)
        .build();
  }

}
