package dev.apres.scaffolding.db.table.filters.rule;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.Facts;

/**
 * The TableFieldAccessRule is used to create access control rules for specified fields in a table.
 *
 * <p>This is used to prevent specific users from reading and or modifying specific fields on specific entities.
 */
public abstract class TableFieldAccessRule extends TableRule<TableFieldAccessDecision> {

  /**
   * The {@link TableFieldAccessDecision} that should be applied when the {@link TableFilterRule#when(Facts)} evaluates to true.
   *
   * @param facts The {@link TableFacts} that cause the rule to trigger.
   * @return The {@link TableFieldAccessDecision} that should be applied
   */
  protected abstract TableFieldAccessDecision decision(@Nonnull TableFacts facts);

  /**
   * Returns the {@link TableFieldAccessRule#decision(TableFacts)} as a unary {@link TableFieldAccessDecision} list.
   *
   * @param facts The working memory elements that triggered the rule.
   * @return The {@link TableFieldAccessRule#decision(TableFacts)} as a unary {@link TableFieldAccessDecision} list.
   */
  @Nonnull
  @Override
  public List<TableFieldAccessDecision> then(@Nonnull final TableFacts facts) {
    return List.of(decision(facts));
  }

}
