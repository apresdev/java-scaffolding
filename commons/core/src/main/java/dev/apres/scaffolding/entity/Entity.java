package dev.apres.scaffolding.entity;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to annotate entity models.
 *
 * <p>All entities must have an {@link OwnershipType} defined.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Entity {

  /**
   * Returns the ownership type.
   *
   * @return The ownership type.
   */
  OwnershipType ownership();

}
