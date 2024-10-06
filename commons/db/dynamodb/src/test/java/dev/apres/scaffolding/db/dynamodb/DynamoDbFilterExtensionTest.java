package dev.apres.scaffolding.db.dynamodb;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFilterDecision;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbFilterExtensionTest extends BaseTest {

  private final ConditionalExpression conditional1 = Expressions.eq(
      Expressions.attribute("foo"),
      Expressions.constant("bar")
  );

  private final ConditionalExpression conditional2 = Expressions.eq(
      Expressions.attribute("bar"),
      Expressions.constant(1)
  );

  private final RuleEngine<TableFacts, TableFilterDecision> noDecisions = RuleEngine.empty();
  private final RuleEngine<TableFacts, TableFilterDecision> singleDecision = (facts) -> List.of(TableFilterDecision.of(conditional1));
  private final RuleEngine<TableFacts, TableFilterDecision> multipleDecision = (facts) -> List.of(
      TableFilterDecision.of(conditional1),
      TableFilterDecision.of(conditional2)
  );

  @Test
  void testNoDecision() {

    final var collection = TableKey.parse("tenant:testPutItem");
    final var entityId = EntityIdentifier.of("Foo", "123");

    final var item = Map.of(
        "pk", AttributeValue.fromS(collection.toString()),
        "sk", AttributeValue.fromS(entityId.toString())
    );

    final var harness = new DynamoDbFilterExtension("myDb", noDecisions);

    final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
    doReturn(item).when(input).items();

    final var output = harness.beforeWrite(input);
    Truth.assertThat(output.transformedItem()).isNull();
    Truth.assertThat(output.additionalConditionalExpression()).isNull();
    Truth.assertThat(output.updateExpression()).isNull();

  }

  @Test
  void testSingleDecision() {

    final var collection = TableKey.parse("tenant:testPutItem");
    final var entityId = EntityIdentifier.of("Foo", "123");

    final var item = Map.of(
        "pk", AttributeValue.fromS(collection.toString()),
        "sk", AttributeValue.fromS(entityId.toString())
    );

    final var harness = new DynamoDbFilterExtension("myDb", singleDecision);

    final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
    doReturn(item).when(input).items();

    final var output = harness.beforeWrite(input);
    Truth.assertThat(output.transformedItem()).isNull();
    Truth.assertThat(output.updateExpression()).isNull();

    Truth.assertThat(output.additionalConditionalExpression().expression()).isEqualTo("#foo = :v_1");
    Truth.assertThat(output.additionalConditionalExpression().expressionNames()).isEqualTo(
        Map.of("#foo", "foo")
    );
    Truth.assertThat(output.additionalConditionalExpression().expressionValues()).isEqualTo(
        Map.of(":v_1", AttributeValue.fromS("bar"))
    );

  }

  @Test
  void testMultipleDecisions() {

    final var collection = TableKey.parse("tenant:testPutItem");
    final var entityId = EntityIdentifier.of("Foo", "123");

    final var item = Map.of(
        "pk", AttributeValue.fromS(collection.toString()),
        "sk", AttributeValue.fromS(entityId.toString())
    );

    final var harness = new DynamoDbFilterExtension("myDb", multipleDecision);

    final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
    doReturn(item).when(input).items();

    final var output = harness.beforeWrite(input);
    Truth.assertThat(output.transformedItem()).isNull();
    Truth.assertThat(output.updateExpression()).isNull();

    Truth.assertThat(output.additionalConditionalExpression().expression()).isEqualTo("(#foo = :v_1) AND (#bar = :v_2)");
    Truth.assertThat(output.additionalConditionalExpression().expressionNames()).isEqualTo(
        Map.of(
            "#foo", "foo",
            "#bar", "bar"
        )
    );
    Truth.assertThat(output.additionalConditionalExpression().expressionValues()).isEqualTo(
        Map.of(
            ":v_1", AttributeValue.fromS("bar"),
            ":v_2", AttributeValue.fromN("1")
        )
    );

  }

}
