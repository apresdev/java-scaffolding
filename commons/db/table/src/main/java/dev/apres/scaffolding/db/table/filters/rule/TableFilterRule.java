package dev.apres.scaffolding.db.table.filters.rule;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.rule.AuthFacts;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.simple.SimpleRule;

/**
 * A {@link SimpleRule} that can apply a {@link ConditionalExpression} to a {@link dev.apres.scaffolding.db.table.TableDbConnector} if the
 * {@link TableFilterRule#when(Facts)} evaluates to true.
 */
public abstract class TableFilterRule implements SimpleRule<TableFacts, TableFilterDecision> {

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

  /**
   * Returns true if the {@link AuthFacts#group()} in the {@link TableFacts#resource()} matches the given group.
   *
   * <p>This is a helper function to simplify the {@link TableFilterRule#when(Facts)} clause code.
   *
   * @param group The group to match on.
   * @param facts The facts provided to the rule.
   * @return true if the {@link AuthFacts#group()} in the {@link TableFacts#resource()} matches the given group.
   */
  protected boolean hasGroup(
      @Nonnull final String group,
      @Nonnull final TableFacts facts
  ) {
    return group.equals(facts.subject().group());
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} ()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableFilterRule#when(Facts)} clause code.
   *
   * @param clazz The class representing the given entity name to match on.
   * @param facts The facts provided to the rule.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} ()} matches the given entity name.
   */
  protected <T> boolean isEntity(
      @Nonnull final Class<T> clazz,
      @Nonnull final TableFacts facts
  ) {
    return isEntity(EntityName.fromClass(clazz), facts);
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} ()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableFilterRule#when(Facts)} clause code.
   *
   * @param entityName The given entity name to match on.
   * @param facts The facts provided to the rule.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} ()} matches the given entity name.
   */
  protected <T> boolean isEntity(
      @Nonnull final String entityName,
      @Nonnull final TableFacts facts
  ) {
    return isEntity(EntityName.of(entityName), facts);
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} ()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableFilterRule#when(Facts)} clause code.
   *
   * @param entityName The given entity name to match on.
   * @param facts The facts provided to the rule.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} ()} matches the given entity name.
   */
  protected <T> boolean isEntity(
      @Nonnull final EntityName entityName,
      @Nonnull final TableFacts facts
  ) {
    return entityName.equals(facts.resource().entityName());
  }

}
