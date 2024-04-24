package dev.apres.scaffolding.rest.javalin.error;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface ApiError {

  @Nonnull
  String message();

  @Nullable
  String description();

  @Nullable
  String path();

}
