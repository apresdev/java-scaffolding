package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * An {@link Operand} that represents a constant value.
 *
 * @param <T> The value type.
 */
@Model
public interface Constant<T> extends Operand {

  /**
   * The constant value.
   *
   * @return The constant value.
   */
  @Nonnull
  T value();

}
