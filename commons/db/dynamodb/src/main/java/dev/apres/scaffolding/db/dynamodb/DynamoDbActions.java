package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.db.dynamodb.DynamoDbConnector.DELETED_AT;

import java.util.Map;
import javax.annotation.Nonnull;

import software.amazon.awssdk.enhanced.dynamodb.internal.operations.OperationName;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.util.Check;

public final class DynamoDbActions {

  /** Hide the constructor of this utility class. */
  private DynamoDbActions() {
    throw new AssertionError();
  }

  @Nonnull
  public static Action action(
      @Nonnull final OperationName operationName,
      @Nonnull final Map<String, AttributeValue> item
  ) {

    Check.notNull(operationName, "operationName");
    Check.notNull(item, "item");

    return switch (operationName) {
      case PUT_ITEM -> Action.Create;
      case UPDATE_ITEM -> {
        if (item.containsKey(DELETED_AT)) {
          yield Action.Delete;
        }
        yield Action.Update;
      }
      case QUERY -> Action.List;
      default -> Action.Retrieve;
    };

  }

}
