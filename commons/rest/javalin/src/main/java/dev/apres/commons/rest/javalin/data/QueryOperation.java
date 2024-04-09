package dev.apres.commons.rest.javalin.data;

import javax.annotation.Nonnull;

import dev.apres.commons.model.annotation.Model;

@Model
public interface QueryOperation {

  @Nonnull
  String columns();

  @Nonnull
  String source();

}
