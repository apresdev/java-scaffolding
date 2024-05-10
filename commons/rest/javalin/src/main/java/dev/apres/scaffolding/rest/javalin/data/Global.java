package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

@Model
public interface Global extends Owner {

  /**
   * Returns the unique identifier for the entity.
   *
   * @return the unique identifier for the entity.
   */
  @Override
  @Nonnull
  @Model.Property(type = PropertyType.COMPUTED)
  default String id() {
    return "*";
  }

}
