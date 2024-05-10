package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.generator.OpenApi;

public interface ModelGenerator {

  void generateModels(
      @Nonnull OperationGeneratorContext context,
      @Nonnull OpenApi annotation
  );

}
