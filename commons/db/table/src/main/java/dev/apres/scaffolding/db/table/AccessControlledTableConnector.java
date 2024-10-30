package dev.apres.scaffolding.db.table;

import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.annotations.VisibleForTesting;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.rule.algorithm.DecisionCombiningAlgorithm;
import dev.apres.scaffolding.rule.algorithm.DecisionCombiningAlgorithms;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Firsts;

/**
 * The AccessControlledTableConnector wraps a concrete TableDbConnector and guards access to all TableDbConnector operations.
 *
 * <p>All access control decisions are made by the provided {@link RuleEngine}.
 */
/* default */ class AccessControlledTableConnector implements TableDbConnector {

  /**
   * The decision combining algorithm.
   */
  private static final DecisionCombiningAlgorithm<AccessControlDecision> combiner = DecisionCombiningAlgorithms.pessimistic();
  /**
   * The delegated TableDbConnector.
   */
  @VisibleForTesting
  @Nonnull
  final TableDbConnector delegate;
  /**
   * The name of the table being guarded.
   */
  @Nonnull
  private final String db;
  /**
   * The rule engine that will make all access control decisions.
   */
  @Nonnull
  private final RuleEngine<TableFacts, AccessControlDecision> ruleEngine;

  /**
   * Creates an instance of an AccessControlledTableConnector.
   *
   * @param db The name of the table being guarded.
   * @param delegate The delegated TableDbConnector.
   * @param ruleEngine The rule engine that will make all access control decisions.
   */
  /* default */ AccessControlledTableConnector(
      @Nonnull final String db,
      @Nonnull final TableDbConnector delegate,
      @Nonnull final RuleEngine<TableFacts, AccessControlDecision> ruleEngine
  ) {

    Check.notEmpty(db, "db");
    Check.notNull(delegate, "delegate");
    Check.notNull(ruleEngine, "ruleEngine");

    this.db = db;
    this.delegate = delegate;
    this.ruleEngine = ruleEngine;
  }

  @Override
  public void terminate() {
    // Do nothing.
    // Note - the delegate connector registers with the Terminator via the delegated register call.
  }

  @Override
  public void register(@Nonnull final Terminator terminator) {
    this.delegate.register(terminator);
  }

  @Override
  public <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> OutputT create(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider
  ) {
    guard(collection, EntityName.fromClass(outputClass), Action.Create);
    return this.delegate.create(outputClass, collection, inputClass, item, idProvider);
  }

  @Override
  public <I, T extends Identifiable<I>> T retrieve(
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {
    guard(collection, EntityName.fromClass(entityClass), Action.Retrieve);
    return this.delegate.retrieve(entityClass, identifier, collection);
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Updateable & Identifiable<IdT>> OutputT update(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    guard(collection, EntityName.fromClass(outputClass), Action.Update);
    return this.delegate.update(outputClass, identifier, collection, inputClass, item);
  }

  @Override
  public <I, T extends Deleteable & Identifiable<I>> void delete(
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {
    guard(collection, EntityName.fromClass(entityClass), Action.Delete);
    this.delegate.delete(entityClass, identifier, collection);
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Createable & Updateable & Identifiable<IdT>> OutputT upsert(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    guard(collection, EntityName.fromClass(outputClass), Action.Upsert);
    return this.delegate.upsert(outputClass, identifier, collection, inputClass, item);
  }

  @Override
  public <T> TableListResponse<T> list(
      @Nonnull final Class<T> entityClass,
      @Nonnull final TableKey collection,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {
    guard(collection, EntityName.fromClass(entityClass), Action.List);
    return this.delegate.list(entityClass, collection, limit, offset);
  }

  /**
   * Guards access to a given resource.
   *
   * @param collection The collection being accessed.
   * @param entityName The name of the entity being accessed.
   * @param action The action being performed on the entity.
   * @throws AccessForbiddenException if the caller is not permitted to perform the given action on the given resource.
   */
  private void guard(
      @Nonnull final TableKey collection,
      @Nonnull final EntityName entityName,
      @Nonnull final Action action
  ) {
    if (isDenied(collection, entityName, action)) {
      throw new AccessForbiddenException(
          Messages.format(
              "{} cannot perform {} on {}",
              AuthContext.get().user().orElse(""), action, entityName.name()
          )
      );
    }
  }

  /**
   * Determines if access is denied.
   *
   * @param collection The collection being accessed.
   * @param entityName The name of the entity being accessed.
   * @param action The action being performed on the entity.
   * @return true if access to the resource is denied.
   */
  private boolean isDenied(
      @Nonnull final TableKey collection,
      @Nonnull final EntityName entityName,
      @Nonnull final Action action
  ) {
    // Create the facts.
    final var facts = TableFacts.from(this.db, collection, entityName, action);

    // Execute the rule engine and combine the decisions.
    final var decisions = combiner.combine(this.ruleEngine.execute(facts));

    // Return the first effect found (there should be only one).
    // If no decisions were made then Deny access (pessimistic). This should not happen, the pessimistic combining algorithm should always return
    // one decision, but adding the extra check here for safety (defense in depth).
    final var decision = Firsts.nonNull(decisions)
        .map(AccessControlDecision::effect)
        .orElse(Effect.Deny);

    // Return true if the effect is Deny.
    return Effect.Deny.equals(decision);
  }

}
