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
    /* default */ class UpsertTestGenerator extends ActionTestGenerator {

  @Inject
    /* default */ UpsertTestGenerator(
      @Nonnull final Resolver resolver,
      @Nonnull final ModelGenerator modelGenerator
  ) {
    super(Action.UPSERT, resolver, modelGenerator);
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
    final var paramIds = extractPathParameters(operation.path());

    return CodeBlock.of(
        """
        // First create the item
        final var createInput = $T.generate(generator);
        final var created = upsertResource(
            $T.format(
                $L
            ),
            $T.class,
            createInput,
            get$LSchema()
        );

        // Next, update the item
        final var updateInput = $T.generate(generator);
        final var output = upsertResource(
            $T.format(
                $L
            ),
            $T.class,
            updateInput,
            get$LSchema()
        );
        """.trim(),
        // First create the item
        generatorClass(context, inputClass),
        Messages.class,
        Stream.concat(
                Stream.of(CodeBlock.of("$S", path)),
                paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
            )
            .collect(CodeBlock.joining(", ")),
        outputClass(context, entity),
        entity,

        // Next, update the item
        generatorClass(context, inputClass),
        Messages.class,
        Stream.concat(
                Stream.concat(
                    Stream.of(CodeBlock.of("$S", path)),
                    paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
                ),
                Stream.of(CodeBlock.of("created.id()"))
            )
            .collect(CodeBlock.joining(", ")),
        outputClass(context, entity),
        entity
    );
  }

  @Override
  protected String methodName(@Nonnull final String entity) {
    return Messages.format("testUpsert{}", CaseFormats.toPascalCase(entity));
  }

  @Override
  protected CodeBlock javaDoc(@Nonnull final ClassName outputClass) {
    return CodeBlock.of(
        """
        Tests upserting a {@link $T}.
        """,
        outputClass
    );
  }

  @Override
  protected CodeBlock postConditions(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    return CodeBlock.of("assertInputMatchesOutput(updateInput, output);");
  }

}
