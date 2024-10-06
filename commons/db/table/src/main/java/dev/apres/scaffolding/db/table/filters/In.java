package dev.apres.scaffolding.db.table.filters;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * A {@link ConditionalExpression} {@link Operator} that checks if a given {@link Operator} is in a list of values.
 */
@Model
public interface In extends Operator, ConditionalExpression {

  /**
   * The target {@link Operand} to search with.
   *
   * @return The target {@link Operand} to search with.
   */
  @Nonnull
  Operand target();

  /**
   * The list of values to be searched.
   *
   * @return The list of values to be searched.
   */
  @Nonnull
  List<Operand> values();

  @Nonnull
  @Override
  default String operator() {
    return "IN";
  }

}
