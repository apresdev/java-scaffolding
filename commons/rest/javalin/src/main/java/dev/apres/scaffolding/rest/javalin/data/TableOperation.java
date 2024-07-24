package dev.apres.scaffolding.rest.javalin.data;

import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

@Model
public interface TableOperation {

  @Nullable
  Class<?> outputClass();

  @Nullable
  Class<?> inputClass();

}
