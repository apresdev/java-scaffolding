package dev.apres.scaffolding.entity;

import java.time.ZonedDateTime;
import javax.annotation.Nonnull;

/**
 * Createable entities are items that can be updated by users of the system.
 */
public interface Updateable {

  /**
   * Gets the {@link ZonedDateTime} the item was last updated.
   *
   * @return the {@link ZonedDateTime} the item was last updated.
   */
  @Nonnull
  ZonedDateTime updatedAt();

}
