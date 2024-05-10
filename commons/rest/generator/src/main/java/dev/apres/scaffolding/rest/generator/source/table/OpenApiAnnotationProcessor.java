package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;
import javax.lang.model.element.TypeElement;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.rest.generator.DaggerModuleProcessor;
import dev.apres.scaffolding.rest.generator.OpenApi;

public interface OpenApiAnnotationProcessor {

  void process(
      @Nonnull ProcessorContext context,
      @Nonnull ProcessedType<OpenApi> processedType,
      @Nonnull TypeElement type,
      @Nonnull OpenApi annotation,
      @Nonnull DaggerModuleProcessor daggerModuleProcessor
  );

}
