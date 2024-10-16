package dev.apres.scaffolding.db.dynamodb;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext;
import software.amazon.awssdk.enhanced.dynamodb.internal.operations.OperationName;
import software.amazon.awssdk.enhanced.dynamodb.update.AddAction;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbVersionExtensionTest extends BaseTest {

  private final DynamoDbVersionExtension harness = new DynamoDbVersionExtension();

  @Test
  void testNoneWriteOperation() {
    final var collection = TableKey.parse("tenant:testNoneWriteOperation");
    final var entityId = EntityIdentifier.of("Foo", "123");

    final var item = Map.of(
        "pk", AttributeValue.fromS(collection.toString()),
        "sk", AttributeValue.fromS(entityId.toString())
    );

    final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
    doReturn(item).when(input).items();
    doReturn(OperationName.NONE).when(input).operationName();

    final var output = harness.beforeWrite(input);
    Truth.assertThat(output.transformedItem()).isNull();
    Truth.assertThat(output.updateExpression()).isNull();
    Truth.assertThat(output.additionalConditionalExpression()).isNull();
  }

  @Nested
  class PutItem {

    @Test
    void testPutItemNoVersion() {
      final var collection = TableKey.parse("tenant:testPutItemNoVersion");
      final var entityId = EntityIdentifier.of("Foo", "123");

      final var item = Map.of(
          "pk", AttributeValue.fromS(collection.toString()),
          "sk", AttributeValue.fromS(entityId.toString())
      );

      final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
      doReturn(item).when(input).items();
      doReturn(OperationName.PUT_ITEM).when(input).operationName();

      final var output = harness.beforeWrite(input);
      Truth.assertThat(output.transformedItem()).isEqualTo(
          Map.of(
              "pk", AttributeValue.fromS(collection.toString()),
              "sk", AttributeValue.fromS(entityId.toString()),
              "version", AttributeValue.fromN("1")
          )
      );
      Truth.assertThat(output.updateExpression()).isNull();
      Truth.assertThat(output.additionalConditionalExpression()).isNull();
    }

    @Test
    void testPutItemWithVersion() {
      final var collection = TableKey.parse("tenant:testPutItemWithVersion");
      final var entityId = EntityIdentifier.of("Foo", "123");

      final var item = Map.of(
          "pk", AttributeValue.fromS(collection.toString()),
          "sk", AttributeValue.fromS(entityId.toString()),
          "version", AttributeValue.fromN("12")
      );

      final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
      doReturn(item).when(input).items();
      doReturn(OperationName.PUT_ITEM).when(input).operationName();

      final var output = harness.beforeWrite(input);
      Truth.assertThat(output.transformedItem()).isEqualTo(
          Map.of(
              "pk", AttributeValue.fromS(collection.toString()),
              "sk", AttributeValue.fromS(entityId.toString()),
              "version", AttributeValue.fromN("13")
          )
      );
      Truth.assertThat(output.updateExpression()).isNull();
      Truth.assertThat(output.additionalConditionalExpression().expression()).isEqualTo("#version = :v_1");
      Truth.assertThat(output.additionalConditionalExpression().expressionNames()).isEqualTo(
          Map.of("#version", "version")
      );
      Truth.assertThat(output.additionalConditionalExpression().expressionValues()).isEqualTo(
          Map.of(":v_1", AttributeValue.fromN("12"))
      );
    }

    @Test
    void testPutItemWithNonNumberVersion() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> {

            final var collection = TableKey.parse("tenant:testPutItemWithNonNumberVersion");
            final var entityId = EntityIdentifier.of("Foo", "123");

            final var item = Map.of(
                "pk", AttributeValue.fromS(collection.toString()),
                "sk", AttributeValue.fromS(entityId.toString()),
                "version", AttributeValue.fromS("abc")
            );

            final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
            doReturn(item).when(input).items();
            doReturn(OperationName.PUT_ITEM).when(input).operationName();

            harness.beforeWrite(input);
          }
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("version must be an integer");
    }

    @Test
    void testPutItemWithNonIntegerVersion() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> {

            final var collection = TableKey.parse("tenant:testPutItemWithNonIntegerVersion");
            final var entityId = EntityIdentifier.of("Foo", "123");

            final var item = Map.of(
                "pk", AttributeValue.fromS(collection.toString()),
                "sk", AttributeValue.fromS(entityId.toString()),
                "version", AttributeValue.fromN("123.456")
            );

            final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
            doReturn(item).when(input).items();
            doReturn(OperationName.PUT_ITEM).when(input).operationName();

            harness.beforeWrite(input);
          }
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("version must be an integer");
    }

  }

  @Nested
  class UpdateItem {

    @Test
    void testUpdateItem() {
      final var collection = TableKey.parse("tenant:testUpdateItem");
      final var entityId = EntityIdentifier.of("Foo", "123");

      final var item = Map.of(
          "pk", AttributeValue.fromS(collection.toString()),
          "sk", AttributeValue.fromS(entityId.toString())
      );

      final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
      doReturn(item).when(input).items();
      doReturn(OperationName.UPDATE_ITEM).when(input).operationName();

      final var output = harness.beforeWrite(input);
      Truth.assertThat(output.transformedItem()).isNull();
      Truth.assertThat(output.updateExpression().deleteActions()).isEmpty();
      Truth.assertThat(output.updateExpression().setActions()).isEmpty();
      Truth.assertThat(output.updateExpression().addActions()).isEqualTo(
          List.of(
              AddAction.builder()
                  .path("version")
                  .value(":inc")
                  .putExpressionValue(":inc", AttributeValue.fromN("1"))
                  .build()
          )
      );
      Truth.assertThat(output.updateExpression().removeActions()).isEmpty();
      Truth.assertThat(output.additionalConditionalExpression()).isNull();
    }

  }

}
