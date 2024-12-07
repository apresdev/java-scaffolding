package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

/**
 * An {@link Operator} is an operator expression.
 */
public interface Operator {

  /**
   * The string representation of the operator.
   *
   * @return The string representation of the operator.
   */
  @Nonnull
  String operator();

}
