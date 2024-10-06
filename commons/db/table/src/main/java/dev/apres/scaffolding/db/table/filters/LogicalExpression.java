package dev.apres.scaffolding.db.table.filters;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * A {@link ConditionalExpression} {@link Operator} that applies a logic algorithm to one or more child {@link ConditionalExpression}s.
 *
 * <p>The primary use case for the {@link LogicalExpression} is to represent {@code AND}, {@code OR}, and {@code NOT} expressions.
 */
@Model
public interface LogicalExpression extends Operator, ConditionalExpression {

  enum Operators {
    AND,
    OR,
    NOT
  }

  /**
   * The child {@link ConditionalExpression}s.
   *
   * @return The child {@link ConditionalExpression}s
   */
  @Nonnull
  List<ConditionalExpression> expressions();

}
