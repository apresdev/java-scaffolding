package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface DataResponse<T> {

  enum ApiStatus {
    success, failure
  }

  @Nonnull
  ApiStatus status();

  @Nullable
  Metadata metadata();

  @Nonnull
  T data();

  @Model
  interface Metadata {

    long total();

  }

}
