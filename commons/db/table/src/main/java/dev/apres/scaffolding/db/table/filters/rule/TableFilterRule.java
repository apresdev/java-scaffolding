package dev.apres.scaffolding.db.table.filters.rule;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.simple.SimpleRule;

/**
 * A {@link SimpleRule} that can apply a {@link ConditionalExpression} to a {@link dev.apres.scaffolding.db.table.TableDbConnector} if the
 * {@link TableFilterRule#when(Facts)} evaluates to true.
 *
 * <p>The primary use case for these rules is to apply row level access controls (i.e. user X is permitted read/write some, but not all Widgets).
 */
public abstract class TableFilterRule extends TableRule<TableFilterDecision> {

  /**
   * The {@link ConditionalExpression} that should be applied when the {@link TableFilterRule#when(Facts)} evaluates to true.
   *
   * @param facts The {@link TableFacts} that cause the rule to trigger.
   * @return The {@link ConditionalExpression} that should be applied
   */
  protected abstract ConditionalExpression conditional(@Nonnull TableFacts facts);

  /**
   * Returns the {@link TableFilterRule#conditional(TableFacts)} as a unary {@link TableFilterDecision} list.
   *
   * @param facts The working memory elements that triggered the rule.
   * @return The {@link TableFilterRule#conditional(TableFacts)} as a unary {@link TableFilterDecision} list.
   */
  @Nonnull
  @Override
  public List<TableFilterDecision> then(@Nonnull final TableFacts facts) {
    return List.of(
        _TableFilterDecision.builder()
            .conditionalExpression(conditional(facts))
            .build()
    );
  }

}
