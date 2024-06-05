package dev.apres.scaffolding.entity;

import java.time.ZonedDateTime;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public interface MutableEntity {

  /**
   * Gets the {@link ZonedDateTime} the item was first created.
   *
   * @return the {@link ZonedDateTime} the item was first created.
   */
  @Nonnull
  ZonedDateTime createdAt();

  /**
   * Gets the {@link ZonedDateTime} the item was last updated.
   *
   * @return the {@link ZonedDateTime} the item was last updated.
   */
  @Nonnull
  ZonedDateTime updatedAt();

  /**
   * Gets the {@link ZonedDateTime} the item was deleted.
   *
   * @return the {@link ZonedDateTime} the item was deleted.
   */
  @Nullable
  ZonedDateTime deletedAt();

}
