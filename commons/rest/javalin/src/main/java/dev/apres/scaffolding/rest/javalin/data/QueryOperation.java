package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface QueryOperation {

  @Nonnull
  String projections();

  @Nonnull
  String source();

}
