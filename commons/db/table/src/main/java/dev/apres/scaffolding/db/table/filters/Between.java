package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * A {@link Between} expression that compares if a given target {@link Operand} is between two {@link Operand} values.
 */
@Model
public interface Between extends Operator, ConditionalExpression {

  /**
   * The target {@link Operand} value to compare.
   *
   * @return The target {@link Operand} value to compare.
   */
  @Nonnull
  Operand target();

  /**
   * The {@link Operand} representing the lower bound.
   *
   * @return The {@link Operand} representing the lower bound.
   */
  @Nonnull
  Operand lower();

  /**
   * The {@link Operand} representing the upper bound.
   *
   * @return The {@link Operand} representing the upper bound.
   */
  @Nonnull
  Operand upper();

  @Nonnull
  @Override
  default String operator() {
    return "BETWEEN";
  }

}
