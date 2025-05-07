package dev.apres.scaffolding.db.dynamodb.filters;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.db.table.filters.Attribute;
import dev.apres.scaffolding.db.table.filters.AttributeExists;
import dev.apres.scaffolding.db.table.filters.AttributeNotExists;
import dev.apres.scaffolding.db.table.filters.Between;
import dev.apres.scaffolding.db.table.filters.Comparator;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.db.table.filters.ConditionalFunction;
import dev.apres.scaffolding.db.table.filters.Constant;
import dev.apres.scaffolding.db.table.filters.Contains;
import dev.apres.scaffolding.db.table.filters.In;
import dev.apres.scaffolding.db.table.filters.LogicalExpression;
import dev.apres.scaffolding.db.table.filters.Operand;
import dev.apres.scaffolding.db.table.filters.Operator;
import dev.apres.scaffolding.db.table.filters.StartsWith;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Loop;

public final class FilterExpressionCompiler {

  /**
   * The mapping of generic table comparator strings to DynamoDb comparators.
   */
  private static final Map<String, String> COMPARATOR_MAP = Map.of(
      "eq", "=",  // Equals
      "neq", "<>",    // Not Equals
      "lt", "<",      // Less than
      "lte", "<=",    // Less than or equals
      "gt", ">",      // Greater than
      "gte", ">="         // Greater than or equals
  );
  private static final int MAX_IN_OPERANDS = 100;

  /**
   * An internal counter used to generate unique value keys.
   */
  @Nonnull
  private final AtomicInteger valueCounter;

  /**
   * Creates an instance of a FilterExpressionCompiler.
   */
  private FilterExpressionCompiler() {
    this.valueCounter = new AtomicInteger(0);
  }

  @Nonnull
  public Expression conditionalExpression(@Nonnull final ConditionalExpression expression) {

    Check.notNull(expression, "expression");

    if (expression instanceof Operator) {
      return operator((Operator) expression);
    }

    if (expression instanceof ConditionalFunction) {
      return conditionalFunction((ConditionalFunction) expression);
    }

    throw new InvalidArgumentException(
        Messages.format("unknown conditional expression [{}]", expression.getClass())
    );
  }

  @Nonnull
  private Expression operator(@Nonnull final Operator operator) {

    if (operator instanceof LogicalExpression) {
      return logicalExpression((LogicalExpression) operator);
    }

    if (operator instanceof Comparator) {
      return comparator((Comparator) operator);
    }

    if (operator instanceof Between) {
      return between((Between) operator);
    }

    if (operator instanceof In) {
      return in((In) operator);
    }

    throw new InvalidArgumentException(
        Messages.format("invalid operator", operator.operator())
    );
  }

  @Nonnull
  private Expression logicalExpression(@Nonnull final LogicalExpression logicalExpression) {

    if ("NOT".equalsIgnoreCase(logicalExpression.operator())) {
      return not(logicalExpression);
    }
    if ("AND".equalsIgnoreCase(logicalExpression.operator())) {
      return and(logicalExpression);
    }
    if ("OR".equalsIgnoreCase(logicalExpression.operator())) {
      return or(logicalExpression);
    }

    throw new InvalidArgumentException(Messages.format("invalid logical operator [{}]", logicalExpression.operator()));

  }

  @Nonnull
  private Expression not(@Nonnull final LogicalExpression logicalExpression) {
    final var child = conditionalExpression(logicalExpression.expressions().get(0));

    return Expression.builder()
        .expression(
            Messages.format("NOT ({})", child.expression())
        )
        .mergeExpressionNames(child.expressionNames())
        .mergeExpressionValues(child.expressionValues())
        .build();
  }

  @Nonnull
  private Expression and(@Nonnull final LogicalExpression logicalExpression) {
    return Expression.and(
        logicalExpression.expressions().stream()
            .map(this::conditionalExpression)
            .collect(Collectors.toList())
    );
  }

  @Nonnull
  private Expression or(@Nonnull final LogicalExpression logicalExpression) {
    return Expression.or(
        logicalExpression.expressions().stream()
            .map(this::conditionalExpression)
            .collect(Collectors.toList())
    );
  }

  @Nonnull
  private Expression between(@Nonnull final Between between) {
    final var builder = Expression.builder();
    return builder.expression(
            Messages.format(
                "{} BETWEEN {} AND {}",
                operand(between.target(), builder),
                operand(between.lower(), builder),
                operand(between.upper(), builder)
            )
        )
        .build();
  }

  @Nonnull
  private Expression in(@Nonnull final In in) {
    return Expression.or(
        Lists.partition(in.values(), MAX_IN_OPERANDS).stream()
            .map(partition -> in(in.target(), partition))
            .collect(Collectors.toList())
    );
  }

  @Nonnull
  private Expression in(@Nonnull final Operand target, @Nonnull List<Operand> values) {
    final var builder = Expression.builder();
    return builder.expression(
            Messages.format(
                "{} IN ({})",
                operand(target, builder),
                Joiner.on(", ")
                    .join(
                        values.stream()
                            .map(o -> this.operand(o, builder))
                            .toList()
                    )
            )
        )
        .build();
  }

  @Nonnull
  private Expression contains(@Nonnull final Contains contains) {
    final var builder = Expression.builder();
    return builder.expression(
            Messages.format(
                "contains({}, {})",
                attribute(contains.path(), builder),
                operand(contains.value(), builder)
            )
        )
        .build();
  }

  @Nonnull
  private Expression attributeExists(@Nonnull final AttributeExists contains) {
    final var builder = Expression.builder();
    return builder.expression(
            Messages.format(
                "attribute_exists({})",
                attribute(contains.path(), builder)
            )
        )
        .build();
  }

  @Nonnull
  private Expression attributeNotExists(@Nonnull final AttributeNotExists contains) {
    final var builder = Expression.builder();
    return builder.expression(
            Messages.format(
                "attribute_not_exists({})",
                attribute(contains.path(), builder)
            )
        )
        .build();
  }

  @Nonnull
  private Expression startsWith(@Nonnull final StartsWith startsWith) {
    final var builder = Expression.builder();
    return builder.expression(
            Messages.format(
                "begins_with({}, {})",
                attribute(startsWith.path(), builder),
                constant(startsWith.substr(), builder)
            )
        )
        .build();
  }

  @Nonnull
  private Expression comparator(@Nonnull final Comparator comparator) {

    final var builder = Expression.builder();

    final var lhs = operand(comparator.lhs(), builder);
    final var op = COMPARATOR_MAP.get(comparator.operator());
    final var rhs = operand(comparator.rhs(), builder);

    Check.that(null != op)
        .otherwise(() -> SimpleMessage.of("invalid comparator [{}]", comparator.operator()));

    return builder
        .expression(Messages.format("{} {} {}", lhs, op, rhs))
        .build();
  }

  @Nonnull
  private String operand(@Nonnull final Operand operand, @Nonnull final Expression.Builder expressionBuilder) {

    if (operand instanceof Attribute) {
      return attribute((Attribute) operand, expressionBuilder);
    }

    if (operand instanceof Constant<?>) {
      return constant((Constant<?>) operand, expressionBuilder);
    }

    throw new InvalidArgumentException(
        Messages.format("invalid operand {}", operand.getClass())
    );
  }

  @Nonnull
  private String attribute(@Nonnull final Attribute attribute, @Nonnull final Expression.Builder expressionBuilder) {
    // Create a unique value key and save the value as an expression value.
    // Note, expression names can only be alphanumerics or underscore, as such if an attribute name contains a dot (".") or a hyphen ("-"), you
    // must use an expression attribute name to replace that attribute's name in the expression.

    final Iterable<String> keys = Loop.map(
        Splitter.on('.').split(attribute.path()),
        (term) -> {
          final var key = Messages.format(
              "#{}",
              term
                  .replaceAll("_", "_u_")
                  .replaceAll("-", "_hyphen_")
          );

          expressionBuilder.putExpressionName(
              key,
              term
          );

          return key;
        }
    );

    return Joiner.on('.').join(keys);
  }

  @Nonnull
  private <T> String constant(@Nonnull final Constant<T> constant, @Nonnull final Expression.Builder expressionBuilder) {
    // Create a unique value key and save the value as an expression value.
    final var key = Messages.format(":v_{}", valueCounter.incrementAndGet());
    expressionBuilder.putExpressionValue(
        key,
        attributeValue(constant.value())
    );

    // Return the key reference
    return key;
  }

  private Expression conditionalFunction(@Nonnull final ConditionalFunction conditionalFunction) {
    if (conditionalFunction instanceof Contains) {
      return contains((Contains) conditionalFunction);
    }

    if (conditionalFunction instanceof AttributeExists) {
      return attributeExists((AttributeExists) conditionalFunction);
    }

    if (conditionalFunction instanceof AttributeNotExists) {
      return attributeNotExists((AttributeNotExists) conditionalFunction);
    }

    if (conditionalFunction instanceof StartsWith) {
      return startsWith((StartsWith) conditionalFunction);
    }

    throw new InvalidArgumentException(
        Messages.format("unsupported condition function {}", conditionalFunction.getClass())
    );
  }

  private <T> AttributeValue attributeValue(@Nonnull final T value) {
    if (value instanceof String) {
      return AttributeValue.fromS((String) value);
    }

    if (value instanceof Number) {
      return AttributeValue.fromN(value.toString());
    }

    if (value instanceof Boolean) {
      return AttributeValue.fromBool((Boolean) value);
    }

    throw new InvalidArgumentException(
        Messages.format("unsupported constant value {}", value)
    );
  }

  public static Expression compile(@Nonnull final ConditionalExpression expression) {
    return new FilterExpressionCompiler().conditionalExpression(expression);
  }

}
