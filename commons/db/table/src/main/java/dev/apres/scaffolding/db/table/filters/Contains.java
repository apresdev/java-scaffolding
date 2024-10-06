package dev.apres.scaffolding.db.table.filters;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * A {@link ConditionalFunction} that returns true if the attribute specified by path contains the given value.
 *
 * <p>The path may be either:
 * <ul>
 *   <li>A String that contains a particular substring.</li>
 *   <li>A Collection that contains a particular element.</li>
 * </ul>
 */
@Model
public interface Contains extends ConditionalFunction {

  /**
   * The path to the attribute to search.
   *
   * @return The path to the attribute to search.
   */
  @Nonnull
  Attribute path();

  /**
   * The substring or element to search for within the given path.
   *
   * @return The substring or element to search for within the given path.
   */
  @Nonnull
  Operand value();

}
