package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.generator.OpenApi;

public interface SourceGenerator {

  void generate(
      @Nonnull OperationGeneratorContext context,
      @Nonnull OpenApi.Source source,
      int ordinal
  );

}
