package io.lavyzon.commons.rest.javalin.data;

import javax.annotation.Nonnull;

import io.lavyzon.commons.model.annotation.Model;

@Model
public interface QueryOperation {

  @Nonnull
  String columns();

  @Nonnull
  String source();

}
