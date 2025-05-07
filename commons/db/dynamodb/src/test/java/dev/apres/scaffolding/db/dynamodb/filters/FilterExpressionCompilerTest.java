package dev.apres.scaffolding.db.dynamodb.filters;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.ConditionalFunction;
import dev.apres.scaffolding.db.table.filters.Expressions;
import dev.apres.scaffolding.db.table.filters.Operand;
import dev.apres.scaffolding.db.table.filters.Operator;
import dev.apres.scaffolding.db.table.filters._Comparator;
import dev.apres.scaffolding.db.table.filters._Constant;
import dev.apres.scaffolding.db.table.filters._LogicalExpression;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;

class FilterExpressionCompilerTest extends BaseTest {

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testNullExpression() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> FilterExpressionCompiler.compile(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("expression must not be null");
  }

  @Test
  void testComplexAttributeName() {
    final var input = Expressions.eq(
        Expressions.attribute("my-complex_attribute.name"),
        Expressions.constant(100)
    );
    final var output = FilterExpressionCompiler.compile(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.expression()).isEqualTo("#my_hyphen_complex_u_attribute.#name = :v_1");
    Truth.assertThat(output.expressionNames()).isEqualTo(
        Map.of(
            "#my_hyphen_complex_u_attribute", "my-complex_attribute",
            "#name", "name"
        )
    );
    Truth.assertThat(output.expressionValues()).isEqualTo(
        Map.of(
            ":v_1", AttributeValue.fromN("100")
        )
    );
  }

  interface UnknownOperator extends Operator, ConditionalExpression {

    @Nonnull
    @Override
    default String operator() {
      return "unknown";
    }

  }

  @Nested
  class CompileErrors {

    @Test
    void testUnknownLogicalExpression() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(_LogicalExpression.builder().operator("unknown").build())
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("invalid logical operator [unknown]");
    }

    @Test
    void testUnknownComparator() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(
              _Comparator.builder()
                  .lhs(Expressions.constant(1))
                  .operator("unknown")
                  .rhs(Expressions.constant(1))
                  .build()
          )
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("invalid comparator [unknown]");
    }

    @Test
    void testUnknownOperand() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(
              Expressions.eq(mock(Operand.class), mock(Operand.class))
          )
      );

      Truth.assertThat(cause).hasMessageThat().startsWith("invalid operand");
    }

    @Test
    void testUnknownOperator() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(mock(UnknownOperator.class))
      );

      Truth.assertThat(cause).hasMessageThat().startsWith("invalid operator");
    }

    @Test
    void testUnknownConditionalFunction() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(mock(ConditionalFunction.class)
          )
      );

      Truth.assertThat(cause).hasMessageThat().startsWith("unsupported condition function");
    }

    @Test
    void testUnknownConditionalExpression() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(mock(ConditionalExpression.class)
          )
      );

      Truth.assertThat(cause).hasMessageThat().startsWith("unknown conditional expression");
    }

    @Test
    void testUnsupportedConstant() {
      final var cause = assertThrows(
          InvalidArgumentException.class,
          () -> FilterExpressionCompiler.compile(
              Expressions.eq(Expressions.attribute("foo"), _Constant.builder().value(Map.of()).build())
          )
      );

      Truth.assertThat(cause).hasMessageThat().startsWith("unsupported constant value {}");
    }

  }

  @Nested
  class Operators {

    @Test
    void testBetween() {
      final var input = Expressions.between(
          Expressions.attribute("total"),
          Expressions.constant(1),
          Expressions.constant(100)
      );
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.expression()).isEqualTo("#total BETWEEN :v_1 AND :v_2");
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#total", "total"
          )
      );
      Truth.assertThat(output.expressionValues()).isEqualTo(
          Map.of(
              ":v_1", AttributeValue.fromN("1"),
              ":v_2", AttributeValue.fromN("100")
          )
      );
    }

    @Test
    void testIn() {
      final var input = Expressions.in(Expressions.attribute("foo"), List.of("a", "b", "c"));
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.expression()).isEqualTo("#foo IN (:v_1, :v_2, :v_3)");
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#foo", "foo"
          )
      );
      Truth.assertThat(output.expressionValues()).isEqualTo(
          Map.of(
              ":v_1", AttributeValue.fromS("a"),
              ":v_2", AttributeValue.fromS("b"),
              ":v_3", AttributeValue.fromS("c")
          )
      );
    }

    @Test
    void testInMoreThanOneHundredOperands() {
      final var values = IntStream.range(0, 150)
          .boxed()
          .toList();
      final var input = Expressions.in(Expressions.attribute("foo"), values);
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      final var part1 = IntStream.range(0, 100)
          .mapToObj(i -> ":v_" + (i + 1))
          .toList();
      final var part2 = IntStream.range(100, 150)
          .mapToObj(i -> ":v_" + (i + 1))
          .toList();
      Truth.assertThat(output.expression())
          .isEqualTo(Messages.format("(#foo IN ({})) OR (#foo IN ({}))", Joiner.on(", ").join(part1), Joiner.on(", ").join(part2)));
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#foo", "foo"
          )
      );
      Truth.assertThat(output.expressionValues()).isEqualTo(
          IntStream.range(0, 150)
              .boxed()
              .collect(Collectors.toMap(i -> ":v_" + (i + 1), i -> AttributeValue.fromN(String.valueOf(i))))
      );
    }

    @Nested
    class Comparators {

      @Test
      void testEquals() {
        final var input = Expressions.eq(Expressions.attribute("foo"), Expressions.constant(true));
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("#foo = :v_1");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromBool(true)));
      }

      @Test
      void testNotEquals() {
        final var input = Expressions.neq(Expressions.attribute("foo"), Expressions.constant(false));
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("#foo <> :v_1");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromBool(false)));
      }

      @Test
      void testLessThan() {
        final var input = Expressions.lt(Expressions.attribute("foo"), Expressions.constant("bar"));
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("#foo < :v_1");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromS("bar")));
      }

      @Test
      void testLessThanOrEquals() {
        final var input = Expressions.lte(Expressions.attribute("foo"), Expressions.constant("bar"));
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("#foo <= :v_1");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromS("bar")));
      }

      @Test
      void testGreaterThan() {
        final var input = Expressions.gt(Expressions.attribute("foo"), Expressions.constant("bar"));
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("#foo > :v_1");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromS("bar")));
      }

      @Test
      void testGreaterThanOrEquals() {
        final var input = Expressions.gte(Expressions.attribute("foo"), Expressions.constant("bar"));
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("#foo >= :v_1");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromS("bar")));
      }

    }

    @Nested
    class LogicalOperators {

      @Test
      void testAnd() {
        final var input = Expressions.and(
            Expressions.attributeNotExists(Expressions.attribute("deletedAt")),
            Expressions.contains(Expressions.attribute("foo"), "apple")
        );
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("(attribute_not_exists(#deletedAt)) AND (contains(#foo, :v_1))");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#deletedAt", "deletedAt",
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromS("apple")));
      }

      @Test
      void testOr() {
        final var input = Expressions.or(
            Expressions.between(Expressions.attribute("count"), Expressions.constant(1), Expressions.constant(10)),
            Expressions.contains(Expressions.attribute("foo"), "orange")
        );
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("(#count BETWEEN :v_1 AND :v_2) OR (contains(#foo, :v_3))");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#count", "count",
                "#foo", "foo"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(
            Map.of(
                ":v_1", AttributeValue.fromN("1"),
                ":v_2", AttributeValue.fromN("10"),
                ":v_3", AttributeValue.fromS("orange")
            )
        );
      }

      @Test
      void testNot() {
        final var input = Expressions.not(
            Expressions.contains(Expressions.attribute("baz"), "pear")
        );
        final var output = FilterExpressionCompiler.compile(input);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.expression()).isEqualTo("NOT (contains(#baz, :v_1))");
        Truth.assertThat(output.expressionNames()).isEqualTo(
            Map.of(
                "#baz", "baz"
            )
        );
        Truth.assertThat(output.expressionValues()).isEqualTo(
            Map.of(
                ":v_1", AttributeValue.fromS("pear")
            )
        );
      }

    }

  }

  @Nested
  class ConditionalFunctions {

    @Test
    void testAttributeExists() {
      final var input = Expressions.attributeExists(
          Expressions.attribute("foo")
      );
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.expression()).isEqualTo("attribute_exists(#foo)");
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#foo", "foo"
          )
      );
      Truth.assertThat(output.expressionValues()).isNull();
    }

    @Test
    void testAttributeNotExists() {
      final var input = Expressions.attributeNotExists(
          Expressions.attribute("bar")
      );
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.expression()).isEqualTo("attribute_not_exists(#bar)");
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#bar", "bar"
          )
      );
      Truth.assertThat(output.expressionValues()).isNull();
    }

    @Test
    void testContains() {
      final var input = Expressions.contains(
          Expressions.attribute("baz"),
          1
      );
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.expression()).isEqualTo("contains(#baz, :v_1)");
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#baz", "baz"
          )
      );
      Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromN("1")));
    }

    @Test
    void testStartsWith() {
      final var input = Expressions.startsWith(
          Expressions.attribute("sk"),
          "Entity:"
      );
      final var output = FilterExpressionCompiler.compile(input);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.expression()).isEqualTo("begins_with(#sk, :v_1)");
      Truth.assertThat(output.expressionNames()).isEqualTo(
          Map.of(
              "#sk", "sk"
          )
      );
      Truth.assertThat(output.expressionValues()).isEqualTo(Map.of(":v_1", AttributeValue.fromS("Entity:")));
    }

  }

}
