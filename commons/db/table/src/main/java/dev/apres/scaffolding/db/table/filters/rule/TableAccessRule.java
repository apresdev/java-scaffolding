package dev.apres.scaffolding.db.table.filters.rule;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.simple.SimpleRule;

/**
 * A {@link SimpleRule} that can apply a {@link AccessControlDecision} to a {@link dev.apres.scaffolding.db.table.TableDbConnector} if the
 * {@link TableAccessRule#when(Facts)} evaluates to true.
 *
 * <p>The primary use case for these rules is to apply entity level access controls (i.e. user X is not permitted read/write Widgets).
 */
public abstract class TableAccessRule extends TableRule<AccessControlDecision> {

  /**
   * The {@link AccessControlDecision} that should be applied when the {@link TableAccessRule#when(Facts)} evaluates to true.
   *
   * @param facts The {@link TableFacts} that cause the rule to trigger.
   * @return The {@link AccessControlDecision} that should be applied
   */
  protected abstract AccessControlDecision decision(@Nonnull TableFacts facts);

  /**
   * Returns the {@link TableAccessRule#decision(TableFacts)} as a unary {@link AccessControlDecision} list.
   *
   * @param facts The working memory elements that triggered the rule.
   * @return The {@link TableAccessRule#decision(TableFacts)} as a unary {@link AccessControlDecision} list.
   */
  @Nonnull
  @Override
  public List<AccessControlDecision> then(@Nonnull final TableFacts facts) {
    return List.of(decision(facts));
  }

}
