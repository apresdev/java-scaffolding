package dev.apres.scaffolding.db.table.filters.rule;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;

import com.google.common.collect.Iterables;

import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.rule.AuthFacts;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.simple.SimpleRule;
import dev.apres.scaffolding.util.Loop;

/**
 * A {@link SimpleRule} that can apply a {@link ConditionalExpression} to a {@link dev.apres.scaffolding.db.table.TableDbConnector} if the
 * {@link TableRule#when(Facts)} evaluates to true.
 */
public abstract class TableRule<D extends Decision> implements SimpleRule<TableFacts, D> {

  /**
   * Returns true if the {@link AuthFacts#group()} in the {@link TableFacts#resource()} matches the given group.
   *
   * <p>This is a helper function to simplify the {@link TableRule#when(Facts)} clause code.
   *
   * @param facts The facts provided to the rule.
   * @param group The group to match on.
   * @return true if the {@link AuthFacts#group()} in the {@link TableFacts#resource()} matches the given group.
   */
  protected boolean hasGroup(
      @Nonnull final TableFacts facts,
      @Nonnull final String... group
  ) {
    return hasGroup(facts, List.of(group));
  }

  protected boolean hasGroup(
      @Nonnull final TableFacts facts,
      @Nonnull final Iterable<String> groups
  ) {
    return Iterables
        .tryFind(
            groups,
            group -> group.equals(facts.subject().group())
        )
        .isPresent();
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableRule#when(Facts)} clause code.
   *
   * @param facts The facts provided to the rule.
   * @param classes The classes representing the given entity name to match on.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   */
  protected final boolean isEntity(
      @Nonnull final TableFacts facts,
      @Nonnull final Class<?>... classes
  ) {
    return isEntity(facts, Loop.map(classes, EntityName::fromClass));
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableRule#when(Facts)} clause code.
   *
   * @param facts The facts provided to the rule.
   * @param entityNames The given entity names to match on.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   */
  protected boolean isEntity(
      @Nonnull final TableFacts facts,
      @Nonnull final String... entityNames
  ) {
    return isEntity(facts, Loop.map(entityNames, EntityName::of));
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableRule#when(Facts)} clause code.
   *
   * @param facts The facts provided to the rule.
   * @param entityNames The given entity names to match on.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   */
  protected boolean isEntity(
      @Nonnull final TableFacts facts,
      @Nonnull final EntityName... entityNames
  ) {
    return isEntity(facts, List.of(entityNames));
  }

  /**
   * Returns true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   *
   * <p>This is a helper function to simplify the {@link TableRule#when(Facts)} clause code.
   *
   * @param facts The facts provided to the rule.
   * @param entityNames The given entity names to match on.
   * @return true if the {@link EntityFacts#entityName()} in the {@link TableFacts#subject()} matches the given entity name.
   */
  protected boolean isEntity(
      @Nonnull final TableFacts facts,
      @Nonnull final Iterable<EntityName> entityNames
  ) {
    return Iterables
        .tryFind(
            entityNames,
            name -> name.equals(facts.resource().entityName())
        )
        .isPresent();
  }

  /**
   * Returns true if that {@link Action} in the {@link TableFacts#action()} {@link Action#isRead()}.
   *
   * @param facts The facts provided to the rule.
   * @return true if that {@link Action} in the {@link TableFacts#action()} {@link Action#isRead()}.
   */
  protected final boolean isRead(@Nonnull final TableFacts facts) {
    return Optional.ofNullable(facts.action())
        .map(Action::isRead)
        .orElse(false);
  }

  /**
   * Returns true if that {@link Action} in the {@link TableFacts#action()} {@link Action#isWrite()}.
   *
   * @param facts The facts provided to the rule.
   * @return true if that {@link Action} in the {@link TableFacts#action()} {@link Action#isWrite()}.
   */
  protected final boolean isWrite(@Nonnull final TableFacts facts) {
    return Optional.ofNullable(facts.action())
        .map(Action::isWrite)
        .orElse(false);
  }

}
