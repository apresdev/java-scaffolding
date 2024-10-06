package dev.apres.scaffolding.db.dynamodb;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
interface Coordinates {

  @Nonnull
  Double latitude();

  @Nonnull
  Double longitude();

}
