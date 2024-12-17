package dev.apres.scaffolding.db.dynamodb;

import java.util.Map;
import javax.annotation.Nonnull;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClientExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext.AfterRead;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext.BeforeWrite;
import software.amazon.awssdk.enhanced.dynamodb.extensions.ReadModification;
import software.amazon.awssdk.enhanced.dynamodb.extensions.WriteModification;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.dynamodb.filters.AttributeValues;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.patterns.chain.Handler;
import dev.apres.scaffolding.patterns.chain.Handlers;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.rule.algorithm.DecisionCombiningAlgorithm;
import dev.apres.scaffolding.rule.algorithm.DecisionCombiningAlgorithms;

public class DynamoDbFieldAccessExtension implements DynamoDbEnhancedClientExtension {

  @Nonnull
  private final String db;

  @Nonnull
  private final RuleEngine<TableFacts, TableFieldAccessDecision> ruleEngine;

  @Nonnull
  private final DecisionCombiningAlgorithm<TableFieldAccessDecision> combiningAlgorithm;

  /* default */ DynamoDbFieldAccessExtension(
      @Nonnull final String db,
      @Nonnull final RuleEngine<TableFacts, TableFieldAccessDecision> ruleEngine
  ) {

    this.db = db;
    this.ruleEngine = ruleEngine;
    this.combiningAlgorithm = DecisionCombiningAlgorithms.groupBy(
        TableFieldAccessDecision::field,
        field -> DecisionCombiningAlgorithms.pessimistic(
            () -> TableFieldAccessDecision.deny(field),
            () -> TableFieldAccessDecision.allow(field)
        )
    );
  }

  @Override
  public WriteModification beforeWrite(final BeforeWrite context) {
    final var item = context.items();

    final var collectionId = TableKey.parse(
        item.get(DynamoDbConnector.PK).s()
    );

    final var itemId = EntityIdentifier.parse(
        item.get(DynamoDbConnector.SK).s()
    );

    final var action = DynamoDbActions.action(context.operationName(), item);

    return WriteModification.builder()
        .transformedItem(
            guard(collectionId, itemId, action, item)
        )
        .build();
  }

  @Override
  public ReadModification afterRead(final AfterRead context) {
    final var item = context.items();

    final var collectionId = TableKey.parse(
        item.get(DynamoDbConnector.PK).s()
    );
    final var itemId = EntityIdentifier.parse(
        item.get(DynamoDbConnector.SK).s()
    );

    return ReadModification.builder()
        .transformedItem(
            redact(collectionId, itemId, item)
        )
        .build();
  }

  /**
   * Throws an AccessForbiddenException if there is a Deny decision that matches an existing field.
   *
   * @param collection The table key for the collection.
   * @param entityId The unique identifier of the entity.
   * @param action The action being performed.
   * @param item The modified item.
   */
  private Map<String, AttributeValue> guard(
      @Nonnull final TableKey collection,
      @Nonnull final EntityIdentifier entityId,
      @Nonnull final Action action,
      @Nonnull final Map<String, AttributeValue> item
  ) {

    // Gather the facts.
    final var facts = TableFacts.from(db, collection, entityId.entity(), action);

    // Invoke the decision engine.
    final var decisions = this.combiningAlgorithm.handle(
        this.ruleEngine.execute(facts)
    );

    // Enforce the decisions.
    return Handlers.chain(
            decisions.stream().map(this::guardField)
        )
        .handle(item);
  }

  /**
   * Removes any item properties if there is a Deny decision that matches existing fields.
   *
   * @param collection The table key for the collection.
   * @param entityId The unique identifier of the entity.
   * @param item The modified item.
   */
  private Map<String, AttributeValue> redact(
      @Nonnull final TableKey collection,
      @Nonnull final EntityIdentifier entityId,
      @Nonnull final Map<String, AttributeValue> item
  ) {

    // Gather the facts.
    final var facts = TableFacts.from(db, collection, entityId.entity(), Action.Retrieve);

    // Invoke the decision engine.
    final var decisions = this.combiningAlgorithm.handle(
        this.ruleEngine.execute(facts)
    );

    // Enforce the decisions.
    return Handlers.chain(
            decisions.stream().map(this::redactField)
        )
        .handle(item);
  }

  /**
   * Creates a handler that enforces a TableFieldAccessDecision.
   *
   * <p>The handler will redact the specified field if the effect of the decision in {@link Effect#Deny}.  Otherwise, the handler will return the
   * item, untouched.
   *
   * @param decision The decision to enforce.
   * @return The handler that enforces a TableFieldAccessDecision.
   */
  private Handler<Map<String, AttributeValue>> guardField(@Nonnull final TableFieldAccessDecision decision) {
    return item -> {
      if (Effect.Deny.equals(decision.effect())) {
        if (AttributeValues.contains(decision.field(), item)) {
          throw new AccessForbiddenException(
              SimpleMessage.of("user does not have permissions to modify the fields at the path [{}]", decision.field())
          );
        }

        // Redact the field as well to ensure it's not included in any requests to the backing table.
        // i.e. we don't want to set the values to null in the backing table.
        return AttributeValues.redact(decision.field(), item);

      }

      return item;
    };
  }

  /**
   * Creates a handler that enforces a TableFieldAccessDecision.
   *
   * <p>The handler will redact the specified field if the effect of the decision in {@link Effect#Deny}.  Otherwise, the handler will return the
   * item, untouched.
   *
   * @param decision The decision to enforce.
   * @return The handler that enforces a TableFieldAccessDecision.
   */
  private Handler<Map<String, AttributeValue>> redactField(@Nonnull final TableFieldAccessDecision decision) {
    return item -> {
      if (Effect.Deny.equals(decision.effect())) {
        return AttributeValues.redact(decision.field(), item);
      }

      return item;
    };
  }

}
