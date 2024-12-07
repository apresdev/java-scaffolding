package dev.apres.scaffolding.blob;

import java.time.ZonedDateTime;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * ObjectMetadata contains meta-data describing an individual object within a given blob store.
 */
@Model
public interface ObjectMetadata {

  /**
   * Returns the path to the object in the given blob store.
   *
   * @return The path to the object in the given blob store.
   */
  @Model.Property(description = "The path to the object in the given blob store.")
  @Nonnull
  String path();

  /**
   * Returns the eTag of the object.
   *
   * @return The eTag of the object.
   */
  @Model.Property(description = "The eTag of the object.")
  @Nonnull
  String etag();

  /**
   * Returns the size of the object, in bytes.
   *
   * @return The size of the object, in bytes.
   */
  @Model.Property(description = "The size of the object, in bytes.")
  @Nonnull
  Long size();

  /**
   * Returns the last modified time of the object.
   *
   * @return The last modified time of the object.
   */
  @Model.Property(description = "The last modified time of the object.")
  @Nonnull
  ZonedDateTime lastModified();

}
