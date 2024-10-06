package dev.apres.scaffolding.db.table.filters;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class ExpressionsTest extends BaseTest implements TestUtilities {

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Operands
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Tests the {@link dev.apres.scaffolding.db.table.filters.Operand} helpers.
   */
  @Nested
  class Operands {

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.Attribute} helpers.
     */
    @Nested
    class Attribute {

      @Test
      void testAttribute() {
        final var operand = Expressions.attribute("id");
        Truth.assertThat(operand.path()).isEqualTo("id");
      }

      @Test
      void testNullAttribute() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.attribute(null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.Constant} helpers.
     */
    @SuppressWarnings("DataFlowIssue")
    @Nested
    class Constant {

      @Test
      void testConstantString() {
        final var input = "test";
        final var operand = Expressions.constant(input);
        Truth.assertThat(operand.value()).isEqualTo(input);
      }

      @Test
      void testConstantNumber() {
        final var input = 1;
        final var operand = Expressions.constant(input);
        Truth.assertThat(operand.value()).isEqualTo(input);
      }

      @Test
      void testConstantBoolean() {
        final var input = false;
        final var operand = Expressions.constant(input);
        Truth.assertThat(operand.value()).isEqualTo(input);
      }

      @Test
      void testNullConstantString() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.constant((String) null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("value must not be null");
      }

      @Test
      void testNullConstantNumber() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.constant((Number) null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("value must not be null");
      }

      @Test
      void testNullConstantBoolean() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.constant((Boolean) null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("value must not be null");
      }

    }

  }

  /**
   * Tests the {@link dev.apres.scaffolding.db.table.filters.Operator} helpers.
   */
  @Nested
  class Operators {

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.In} helpers.
     */
    @Nested
    class In {

      @Test
      void testIn() {
        final var target = Expressions.attribute("foo");
        final var values = List.of("bar");

        final var output = Expressions.in(target, values);
        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.target()).isSameInstanceAs(target);
        Truth.assertThat(output.values()).isEqualTo(List.of(Expressions.constant("bar")));
      }

      @Test
      void testInNullTarget() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.in(null, List.of("1"))
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("target must not be null");
      }

      @Test
      void testInNullValues() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.in(mock(Operand.class), null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("values must not be null");
      }

      @Test
      void testInEmptyValues() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.in(mock(Operand.class), List.of())
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("values must not be empty");
      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.Between} helpers.
     */
    @Nested
    class Between {

      @Test
      void testBetween() {
        final var target = mock(Operand.class);
        final var lower = mock(Operand.class);
        final var upper = mock(Operand.class);

        final var output = Expressions.between(target, lower, upper);
        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.target()).isSameInstanceAs(target);
        Truth.assertThat(output.lower()).isSameInstanceAs(lower);
        Truth.assertThat(output.upper()).isSameInstanceAs(upper);
      }

      @Test
      void testBetweenNullTarget() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.between(null, mock(Operand.class), mock(Operand.class))
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("target must not be null");
      }

      @Test
      void testBetweenNullLower() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.between(mock(Operand.class), null, mock(Operand.class))
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("lower must not be null");
      }

      @Test
      void testBetweenNullUpper() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> Expressions.between(mock(Operand.class), mock(Operand.class), null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("upper must not be null");
      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.LogicalExpression} helpers.
     */
    @Nested
    class LogicalExpressions {

      /**
       * Tests the AND operator.
       */
      @Nested
      class And {

        @Test
        void testAnd() {
          final var op1 = mock(ConditionalExpression.class);
          final var op2 = mock(ConditionalExpression.class);
          final var output = Expressions.and(op1, op2);

          Truth.assertThat(output).isNotNull();
          Truth.assertThat(output.operator()).isEqualTo("AND");
          Truth.assertThat(output.expressions()).isEqualTo(List.of(op1, op2));
        }

        @Test
        void testAndNullExpression() {
          final var cause = assertThrows(
              InvalidArgumentException.class,
              () -> Expressions.and((Iterable<ConditionalExpression>) null)
          );

          Truth.assertThat(cause).hasMessageThat().isEqualTo("expressions must not be null");
        }

        @Test
        void testAndEmptyExpressions() {
          final var cause = assertThrows(
              InvalidArgumentException.class,
              Expressions::and
          );

          Truth.assertThat(cause).hasMessageThat().isEqualTo("expressions must not be empty");
        }

      }

      /**
       * Tests the OR operator.
       */
      @Nested
      class Or {

        @Test
        void testOr() {
          final var op1 = mock(ConditionalExpression.class);
          final var op2 = mock(ConditionalExpression.class);
          final var output = Expressions.or(op1, op2);

          Truth.assertThat(output).isNotNull();
          Truth.assertThat(output.operator()).isEqualTo("OR");
          Truth.assertThat(output.expressions()).isEqualTo(List.of(op1, op2));
        }

        @Test
        void testOrNullExpression() {
          final var cause = assertThrows(
              InvalidArgumentException.class,
              () -> Expressions.or((Iterable<ConditionalExpression>) null)
          );

          Truth.assertThat(cause).hasMessageThat().isEqualTo("expressions must not be null");
        }

        @Test
        void testOrEmptyExpressions() {
          final var cause = assertThrows(
              InvalidArgumentException.class,
              Expressions::or
          );

          Truth.assertThat(cause).hasMessageThat().isEqualTo("expressions must not be empty");
        }

      }

      /**
       * Tests the NOT operator.
       */
      @Nested
      class Not {

        @Test
        void testNot() {
          final var op = mock(ConditionalExpression.class);
          final var output = Expressions.not(op);

          Truth.assertThat(output).isNotNull();
          Truth.assertThat(output.operator()).isEqualTo("NOT");
          Truth.assertThat(output.expressions()).isEqualTo(List.of(op));
        }

        @Test
        void testNotNullExpression() {
          final var cause = assertThrows(
              InvalidArgumentException.class,
              () -> Expressions.not(null)
          );

          Truth.assertThat(cause).hasMessageThat().isEqualTo("expression must not be null");
        }

      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.Comparator} helpers.
     */
    @Nested
    class Comparators {

      @ParameterizedTest(name = "{0}")
      @MethodSource("operators")
      void testSuccess(@Nonnull final String operator, @Nonnull final BiFunction<Operand, Operand, Comparator> comparator) {
        final var lhs = Expressions.attribute("id");
        final var rhs = Expressions.constant("test");
        final var output = comparator.apply(lhs, rhs);

        Truth.assertThat(output.operator()).isEqualTo(operator);
        Truth.assertThat(output.lhs()).isSameInstanceAs(lhs);
        Truth.assertThat(output.rhs()).isSameInstanceAs(rhs);
      }

      @ParameterizedTest(name = "{0}")
      @MethodSource("operators")
      void testNullLhs(@Nonnull final String ignored, @Nonnull final BiFunction<Operand, Operand, Comparator> comparator) {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> comparator.apply(null, mock(Operand.class))
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("lhs must not be null");
      }

      @ParameterizedTest(name = "{0}")
      @MethodSource("operators")
      void testNullRhs(@Nonnull final String ignored, @Nonnull final BiFunction<Operand, Operand, Comparator> comparator) {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> comparator.apply(mock(Operand.class), null)
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("rhs must not be null");
      }

      static Stream<Arguments> operators() {
        return Stream.of(
            Arguments.of("eq", (BiFunction<Operand, Operand, Comparator>) Expressions::eq),
            Arguments.of("neq", (BiFunction<Operand, Operand, Comparator>) Expressions::neq),
            Arguments.of("lt", (BiFunction<Operand, Operand, Comparator>) Expressions::lt),
            Arguments.of("lte", (BiFunction<Operand, Operand, Comparator>) Expressions::lte),
            Arguments.of("gt", (BiFunction<Operand, Operand, Comparator>) Expressions::gt),
            Arguments.of("gte", (BiFunction<Operand, Operand, Comparator>) Expressions::gte)
        );
      }

    }

  }

  /**
   * Tests the {@link dev.apres.scaffolding.db.table.filters.ConditionalFunction} helpers.
   */
  @Nested
  class ConditionalFunctions {

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.AttributeExists} helpers.
     */
    @Nested
    class AttributeExists {

      @Test
      void testAttributeExistsOperand() {
        final var target = Expressions.attribute("foo");
        final var output = Expressions.attributeExists(target);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isEqualTo(target);
      }

      @Test
      void testAttributeExistsString() {
        final var output = Expressions.attributeExists("foo");

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isEqualTo(Expressions.attribute("foo"));
      }

      @Test
      void testAttributeExistsNullOperand() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.attributeExists((Attribute) null);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

      @Test
      void testAttributeExistsNullString() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.attributeExists((String) null);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.AttributeNotExists} helpers.
     */
    @Nested
    class AttributeNotExists {

      @Test
      void testAttributeNotExistsOperand() {
        final var target = Expressions.attribute("foo");
        final var output = Expressions.attributeNotExists(target);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isEqualTo(target);
      }

      @Test
      void testAttributeNotExistsString() {
        final var output = Expressions.attributeNotExists("foo");

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isEqualTo(Expressions.attribute("foo"));
      }

      @Test
      void testAttributeNotExistsNullOperand() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.attributeNotExists((Attribute) null);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

      @Test
      void testAttributeNotExistsNullString() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.attributeNotExists((String) null);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.Contains} helpers.
     */
    @Nested
    class Contains {

      @Test
      void testContainsString() {
        final var target = Expressions.attribute("foo");
        final var value = "test";
        final var output = Expressions.contains(target, value);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isSameInstanceAs(target);
        Truth.assertThat(((Constant<?>) output.value()).value()).isEqualTo(value);
      }

      @Test
      void testContainsNumber() {
        final var target = Expressions.attribute("foo");
        final var value = 1;
        final var output = Expressions.contains(target, value);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isSameInstanceAs(target);
        Truth.assertThat(((Constant<?>) output.value()).value()).isEqualTo(value);
      }

      @Test
      void testContainsBoolean() {
        final var target = Expressions.attribute("foo");
        final var value = true;
        final var output = Expressions.contains(target, value);

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isSameInstanceAs(target);
        Truth.assertThat(((Constant<?>) output.value()).value()).isEqualTo(value);
      }

      @Test
      void testContainsNullPath() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.contains(null, 1);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

      @Test
      void testContainsNullValue() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.contains(Expressions.attribute("foo"), (String) null);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("value must not be null");
      }

    }

    /**
     * Tests the {@link dev.apres.scaffolding.db.table.filters.StartsWith} helpers.
     */
    @Nested
    class StartsWith {

      @Test
      void testStartsWith() {
        final var target = Expressions.attribute("foo");
        final var output = Expressions.startsWith(target, "bar");

        Truth.assertThat(output).isNotNull();
        Truth.assertThat(output.path()).isSameInstanceAs(target);
        Truth.assertThat(output.substr()).isEqualTo(Expressions.constant("bar"));
      }

      @Test
      void testStartsWithNullPath() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.startsWith(null, "1");
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
      }

      @Test
      void testStartsWithNullValue() {
        final var cause = assertThrows(
            InvalidArgumentException.class,
            () -> {
              Expressions.startsWith(Expressions.attribute("foo"), null);
            }
        );

        Truth.assertThat(cause).hasMessageThat().isEqualTo("substr must not be null");
      }

    }

  }

}
