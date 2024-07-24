package dev.apres.scaffolding.rest.generator.source.table;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.processing.Generated;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeSpec;

import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.OpenApi.Source;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.javalin.data.TableEndpoint;
import dev.apres.scaffolding.util.CaseFormats;

/* default */ class TableOperationsGenerator implements SourceGenerator {

  @Nonnull
  private final OperationIndex index;

  @Nonnull
  private final Map<Action, OperationGenerator> generators;

  @Inject
    /* default */ TableOperationsGenerator(
      @Nonnull final OperationIndex index,
      @Nonnull final Set<OperationGenerator> generatorSet
  ) {
    this.index = index;
    this.generators = generatorSet.stream()
        .collect(
            ImmutableMap.toImmutableMap(
                OperationGenerator::action,
                Function.identity()
            )
        );
  }

  @Override
  public void generate(@Nonnull final OperationGeneratorContext context, @Nonnull final Source source, final int ordinal) {

    final var className = JavaPoet.generatedClassFrom(
        ClassName.get(context.processedType().type()),
        (name) -> Messages.format(
            "_{}_{}_{}_EndPoint",
            name,
            CaseFormats.toPascalCase(source.db()),
            ordinal
        )
    );

    // Start building the table endpoint
    final var generated = TypeSpec.classBuilder(className)
        .addAnnotation(JavaPoet.annotation(
            Generated.class,
            JavaPoet.arrayInitializer(Stream.of(ClassName.get(TableOperationsGenerator.class)))
        ))
        .addAnnotation(Singleton.class)
        .superclass(ClassName.get(TableEndpoint.class))
        .addMethod(
            MethodSpec.constructorBuilder()
                .addStatement("super($S)", source.db())
                .addAnnotation(Inject.class)
                .build()
        );

    Arrays.stream(source.operations())
        .forEach(operation -> {
          generated.addMethod(generateOperation(context, operation));
          context.daggerModuleProcessor().process(operation, index.getPath(operation), className, index.getHandlerType(operation));
        });

    JavaPoet.writeGenerated(
        context.processorContext().filer(),
        context.processorContext()::info,
        context.processorContext()::error,
        generated,
        className,
        source.db()
    );

  }

  @VisibleForTesting
  MethodSpec generateOperation(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final OpenApi.Operation operation
  ) {

    return Optional.ofNullable(generators.get(operation.action()))
        .orElseThrow(
            () -> new UnsupportedOperationException(
                Messages.format("unsupported table operation {}", operation.action())
            )
        )
        .generate(context, operation);
  }

}
