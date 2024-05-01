package dev.apres.scaffolding.rest;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface RestError {

  @Nonnull
  String message();

  @Nullable
  String description();

  @Nullable
  String path();

}
