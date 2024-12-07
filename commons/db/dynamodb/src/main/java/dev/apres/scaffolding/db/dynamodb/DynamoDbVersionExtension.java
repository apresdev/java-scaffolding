package dev.apres.scaffolding.db.dynamodb;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nonnull;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClientExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext;
import software.amazon.awssdk.enhanced.dynamodb.extensions.WriteModification;
import software.amazon.awssdk.enhanced.dynamodb.internal.operations.OperationName;
import software.amazon.awssdk.enhanced.dynamodb.update.AddAction;
import software.amazon.awssdk.enhanced.dynamodb.update.UpdateExpression;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.dynamodb.filters.FilterExpressionCompiler;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/* default */ class DynamoDbVersionExtension implements DynamoDbEnhancedClientExtension {

  public static final String INITIAL_VERSION = "1";
  public static final AttributeValue INCREMENT = AttributeValue.fromN("1");
  public static final String VERSION = "version";

  // 1. In a custom extension, use an UpdateExpression to define what action to take before
  //    an item is updated.
  @Override
  public WriteModification beforeWrite(@Nonnull final DynamoDbExtensionContext.BeforeWrite context) {
    Check.notNull(context, "context");

    if (OperationName.PUT_ITEM.equals(context.operationName())) {
      return onPutItem(context);
    }

    if (OperationName.UPDATE_ITEM.equals(context.operationName())) {
      return incrementVersion();
    }

    return WriteModification.builder().build();
  }

  private static WriteModification onPutItem(@Nonnull final DynamoDbExtensionContext.BeforeWrite context) {
    final var item = new HashMap<>(context.items());

    if (item.containsKey(VERSION)) {
      return putItemWithVersionCondition(item);
    }

    return putItemWithInitialVersion(item);
  }

  @Nonnull
  private static WriteModification putItemWithInitialVersion(@Nonnull final Map<String, AttributeValue> item) {
    item.put(VERSION, AttributeValue.fromN(INITIAL_VERSION));
    return WriteModification.builder()
        .transformedItem(item)
        .build();
  }

  @Nonnull
  private static WriteModification putItemWithVersionCondition(@Nonnull final Map<String, AttributeValue> item) {
    Check.that(null != item.get(VERSION).n())
        .otherwise(() -> SimpleMessage.of("version must be an integer"));

    try {
      final var oldVersion = Integer.parseInt(item.get(VERSION).n());
      final var newVersion = oldVersion + 1;

      item.put(VERSION, AttributeValue.fromN(Integer.toString(newVersion)));
      return WriteModification.builder()
          .transformedItem(item)
          .additionalConditionalExpression(
              FilterExpressionCompiler.compile(
                  Expressions.eq(
                      Expressions.attribute(VERSION),
                      Expressions.constant(oldVersion)
                  )
              )
          )
          .build();
    } catch (final NumberFormatException e) {
      throw new InvalidArgumentException("version must be an integer", e);
    }
  }

  private static WriteModification incrementVersion() {
    return WriteModification.builder().updateExpression(
        UpdateExpression.builder()
            .addAction(
                AddAction.builder()
                    .path(VERSION)
                    .value(":inc")
                    .putExpressionValue(":inc", INCREMENT)
                    .build()
            )
            .build()
    ).build();
  }

}
