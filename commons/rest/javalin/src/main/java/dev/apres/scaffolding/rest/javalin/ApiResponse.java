package dev.apres.scaffolding.rest.javalin;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface ApiResponse<T> {

  enum ApiStatus {
    success, failure
  }

  @Nonnull
  ApiStatus status();

  @Nullable
  Metadata metadata();

  @Nullable
  T data();

  @Model
  interface Metadata {

    long total();

  }

}
