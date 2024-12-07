package dev.apres.scaffolding.entity;

import java.time.ZonedDateTime;
import javax.annotation.Nullable;

/**
 * Createable entities are items that can be deleted by users of the system.
 */
public interface Deleteable {

  /**
   * Gets the {@link ZonedDateTime} the item was deleted.
   *
   * @return the {@link ZonedDateTime} the item was deleted.
   */
  @Nullable
  ZonedDateTime deletedAt();

}
