package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rest.generator.DaggerModuleProcessor;
import dev.apres.scaffolding.rest.generator.OpenApi;

@SuppressWarnings("NullableProblems")
@Model
public interface OperationGeneratorContext {

  @Nonnull
  ProcessorContext processorContext();

  @Nonnull
  ProcessedType<OpenApi> processedType();

  @Nonnull
  String packageName();

  @Nonnull
  DaggerModuleProcessor daggerModuleProcessor();

}
