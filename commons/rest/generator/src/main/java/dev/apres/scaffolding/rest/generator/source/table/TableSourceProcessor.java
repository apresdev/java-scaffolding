package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;

import com.google.common.collect.ImmutableMultimap;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.rest.generator.DaggerModuleProcessor;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.OpenApi.Implementation;
import dev.apres.scaffolding.util.Check;

/* default */ class TableSourceProcessor implements OpenApiAnnotationProcessor {

  @Nonnull
  private final ModelGenerator modelGenerator;
  @Nonnull
  private final SourceGenerator sourceGenerator;

  @Inject
    /* default */ TableSourceProcessor(
      @Nonnull final ModelGenerator modelGenerator,
      @Nonnull final SourceGenerator sourceGenerator
  ) {
    this.modelGenerator = modelGenerator;
    this.sourceGenerator = sourceGenerator;
  }

  @Override
  public void process(
      @Nonnull final ProcessorContext context,
      @Nonnull final ProcessedType<OpenApi> processedType,
      @Nonnull final TypeElement type,
      @Nonnull final OpenApi annotation,
      @Nonnull final DaggerModuleProcessor daggerModuleProcessor
  ) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Initialize the context.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var generatorContext = _OperationGeneratorContext.builder()
        .processorContext(context)
        .processedType(processedType)
        .packageName(getPackageElement(type).getQualifiedName().toString())
        .daggerModuleProcessor(daggerModuleProcessor)
        .build();

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // First, we generate every possible model that will be used by a table source operation.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    modelGenerator.generateModels(generatorContext, annotation);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Next we generate a TableEndpoint handler for every table source.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var entityIndex = ImmutableMultimap.<String, OpenApi.Operation>builder();
    for (var ordinal = 0; ordinal < annotation.sources().length; ordinal++) {
      final var source = annotation.sources()[ordinal];
      if (source.implementation().equals(Implementation.TABLE)) {

        // Generate the end-point.
        sourceGenerator.generate(generatorContext, source, ordinal);

        // Index all operations by entity.
        for (final var operation : source.operations()) {
          Check.notEmpty(operation.entity(), "entity");
          entityIndex.put(operation.entity(), operation);
        }
      }
    }

  }

  @Nonnull
  private PackageElement getPackageElement(@Nonnull final TypeElement type) {
    Element enclosing = type;
    while (enclosing.getKind() != ElementKind.PACKAGE) {
      enclosing = enclosing.getEnclosingElement();
    }
    return (PackageElement) enclosing;
  }

}
