package dev.apres.scaffolding.rest.generator;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;

@SuppressWarnings("NullableProblems")
@Model
public interface OperationDescriptor {

  @Nonnull
  String operationId();

  @Nonnull
  Action operation();

  @Nonnull
  String entity();

}
