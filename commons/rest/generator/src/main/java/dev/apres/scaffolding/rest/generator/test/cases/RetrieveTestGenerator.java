package dev.apres.scaffolding.rest.generator.test.cases;

import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.test.models.ModelGenerator;
import dev.apres.scaffolding.util.CaseFormats;

@SuppressWarnings("CPD-START")
    /* default */ class RetrieveTestGenerator extends ActionTestGenerator {

  @Inject
    /* default */ RetrieveTestGenerator(
      @Nonnull final Resolver resolver,
      @Nonnull final ModelGenerator modelGenerator
  ) {
    super(Action.RETRIEVE, resolver, modelGenerator);
  }

  @Override
  protected CodeBlock testHarness(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    final var path = convertPathToMessageFormat(operation.path());
    final var pathParams = extractPathParameters(operation.path());

    final var paramIds = pathParams.stream()
        .filter(paramId -> !paramId.equalsIgnoreCase(entity + "Id"))
        .toList();

    final var isSingleton = pathParams.stream().anyMatch(paramId -> !paramId.equalsIgnoreCase(entity + "Id"));

    return CodeBlock.of(
        """
        // Next, retrieve the item
        final var output = retrieveResource(
          $T.format(
              $L
          ),
          $T.class,
          get$LSchema()
        );
        """.trim(),
        Messages.class,
        Stream.concat(
                Stream.concat(
                    Stream.of(CodeBlock.of("$S", path)),
                    paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
                ),
                isSingleton ? Stream.of() : Stream.of(CodeBlock.of("created.id()"))
            )
            .collect(CodeBlock.joining(", ")),
        outputClass(context, entity),
        entity
    );
  }

  @Override
  protected String methodName(@Nonnull final String entity) {
    return Messages.format("testRetrieve{}", CaseFormats.toPascalCase(entity));
  }

  @Override
  protected CodeBlock javaDoc(@Nonnull final ClassName outputClass) {
    return CodeBlock.of(
        """
        Tests retrieving an existing {@link $T}.
        """,
        outputClass
    );
  }

  @Override
  protected CodeBlock preConditions(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    return createTableItem(context, operation, entity, outputClass, inputClass);
  }

  @Override
  protected CodeBlock postConditions(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    return CodeBlock.of("assertInputMatchesOutput(createInput, output);");
  }

}
