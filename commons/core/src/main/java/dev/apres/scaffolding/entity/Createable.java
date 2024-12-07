package dev.apres.scaffolding.entity;

import java.time.ZonedDateTime;
import javax.annotation.Nonnull;

/**
 * Createable entities are items that can be created by users of the system.
 */
public interface Createable {

  /**
   * Gets the {@link ZonedDateTime} the item was first created.
   *
   * @return the {@link ZonedDateTime} the item was first created.
   */
  @Nonnull
  ZonedDateTime createdAt();

}
