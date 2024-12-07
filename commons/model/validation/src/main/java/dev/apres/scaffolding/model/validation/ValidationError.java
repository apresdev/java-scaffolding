package dev.apres.scaffolding.model.validation;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.model.annotation.Model;

/**
 * An error to be reported.
 */
@Model
public interface ValidationError extends Message {

  @Nonnull
  default String path() {
    return "";
  }

  static ValidationError from(@Nonnull final String message) {
    return _ValidationError.builder().message(message).build();
  }

  static ValidationError from(@Nonnull final String message, @Nonnull final String path) {
    return _ValidationError.builder().path(path).message(message).build();
  }

}
