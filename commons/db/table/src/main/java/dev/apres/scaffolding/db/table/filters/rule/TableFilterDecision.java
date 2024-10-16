package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.Decision;

@Model
public interface TableFilterDecision extends Decision {

  @Nonnull
  ConditionalExpression conditionalExpression();

  static TableFilterDecision of(@Nonnull final ConditionalExpression conditionalExpression) {
    return _TableFilterDecision.builder()
        .conditionalExpression(conditionalExpression)
        .build();
  }

}
