package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * A {@link Comparator} is a binary operator that compares two value.
 */
@Model
public interface Comparator extends Operator, ConditionalExpression {

  /**
   * The {@link Operand} that represents the left-hand-side of the comparator.
   *
   * @return The {@link Operand} that represents the left-hand-side of the comparator.
   */
  @Nonnull
  Operand lhs();

  /**
   * The {@link Operand} that represents the right-hand-side of the comparator.
   *
   * @return The {@link Operand} that represents the right-hand-side of the comparator.
   */
  @Nonnull
  Operand rhs();

}
