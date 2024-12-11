package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.db.dynamodb.DynamoDbConnector.DELETED_AT;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import software.amazon.awssdk.enhanced.dynamodb.internal.operations.OperationName;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

@SuppressWarnings({ "DataFlowIssue", "unchecked" })
class DynamoDbActionsTest extends BaseTest implements TestUtilities {

  @Test
  void testActionNullOperationName() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> DynamoDbActions.action(null, mock(Map.class))
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("operationName must not be null");
  }

  @Test
  void testActionNullItem() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> DynamoDbActions.action(mock(OperationName.class), null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("item must not be null");
  }

  @ParameterizedTest(name = "{2}")
  @MethodSource("actions")
  void testAction(@Nonnull final OperationName operationName, @Nonnull final Map<String, AttributeValue> item, @Nonnull final Action expected) {

    final var output = DynamoDbActions.action(operationName, item);

    Truth.assertThat(output).isEqualTo(expected);
  }

  static Stream<Arguments> actions() {
    return Stream.of(
        Arguments.of(OperationName.PUT_ITEM, Map.of(), Action.Create),
        Arguments.of(OperationName.UPDATE_ITEM, Map.of(), Action.Update),
        Arguments.of(OperationName.UPDATE_ITEM, Map.of(DELETED_AT, AttributeValue.fromS("")), Action.Delete),
        Arguments.of(OperationName.QUERY, Map.of(), Action.List),
        Arguments.of(OperationName.GET_ITEM, Map.of(), Action.Retrieve)
    );
  }

}
