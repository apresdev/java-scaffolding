package dev.apres.scaffolding.db.dynamodb;

import java.util.Optional;
import javax.annotation.Nonnull;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClientExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext;
import software.amazon.awssdk.enhanced.dynamodb.extensions.WriteModification;

import dev.apres.scaffolding.db.dynamodb.filters.FilterExpressionCompiler;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.util.Loop;

/**
 * The DynamoDbFilterExtension adds optional {@link ConditionalExpression} to write operations, based on the decisions made by a given
 * {@link RuleEngine}.
 *
 * <p>This ensures that every write operation is restricted based on the user supplied
 * {@link dev.apres.scaffolding.db.table.filters.rule.TableFilterRule}s.
 */
/* default */ class DynamoDbFilterExtension implements DynamoDbEnhancedClientExtension {

  @Nonnull
  private final String db;

  @Nonnull
  private final RuleEngine<TableFacts, TableFilterDecision> ruleEngine;

  /* default */ DynamoDbFilterExtension(
      @Nonnull final String db,
      @Nonnull final RuleEngine<TableFacts, TableFilterDecision> ruleEngine
  ) {
    this.db = db;
    this.ruleEngine = ruleEngine;

  }

  @Override
  public WriteModification beforeWrite(@Nonnull final DynamoDbExtensionContext.BeforeWrite context) {
    final var item = context.items();
    final var collectionId = TableKey.parse(
        item.get(DynamoDbConnector.PK).s()
    );
    final var itemId = EntityIdentifier.parse(
        item.get(DynamoDbConnector.SK).s()
    );

    final var builder = WriteModification.builder();

    this.filter(collectionId, itemId)
        .ifPresent(
            expression -> builder.additionalConditionalExpression(
                FilterExpressionCompiler.compile(expression)
            )
        );

    return builder.build();

  }

  private Optional<ConditionalExpression> filter(@Nonnull final TableKey collection, @Nonnull final EntityIdentifier entityId) {

    final var facts = TableFacts.from(db, collection, entityId.entity());
    final var decisions = this.ruleEngine.execute(facts);

    if (decisions.isEmpty()) {
      return Optional.empty();
    }

    if (decisions.size() == 1) {
      return Optional.of(decisions.get(0).conditionalExpression());
    }

    return Optional.of(
        Expressions.and(
            Loop.map(decisions, TableFilterDecision::conditionalExpression)
        )
    );

  }

}
