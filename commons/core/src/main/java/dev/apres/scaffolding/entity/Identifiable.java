package dev.apres.scaffolding.entity;

import javax.annotation.Nonnull;

/**
 * An {@link Identifiable} is any entity that has a unique identifier property.
 *
 * @param <T> The type of the unique identifier.
 */
public interface Identifiable<T> {

  /**
   * Returns the unique identifier for the entity.
   *
   * @return the unique identifier for the entity.
   */
  @Nonnull
  T id();

}
