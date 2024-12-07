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

/* default */ class DeleteTestGenerator extends ActionTestGenerator {

  @Inject
    /* default */ DeleteTestGenerator(
      @Nonnull final Resolver resolver,
      @Nonnull final ModelGenerator modelGenerator
  ) {
    super(Action.DELETE, resolver, modelGenerator);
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
    final var paramIds = extractPathParameters(operation.path()).stream()
        .filter(paramId -> !paramId.equalsIgnoreCase(entity + "Id"))
        .toList();

    return
        CodeBlock.of(
            """
            // Next, delete the item
            deleteResource(
              $T.format(
                $L
              )
            );

            // Next, try to delete it again, this time it should fail with a 404 Not Found
            deleteResource(
              $T.format(
                $L
              ),
              404
            );
            """.trim(),

            // Next, delete the item
            Messages.class,
            Stream.concat(
                    Stream.concat(
                        Stream.of(CodeBlock.of("$S", path)),
                        paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
                    ),
                    Stream.of(CodeBlock.of("created.id()"))
                )
                .collect(CodeBlock.joining(", ")),

            // Next, try to delete it again, this time it should fail with a 404 Not Found
            Messages.class,
            Stream.concat(
                    Stream.concat(
                        Stream.of(CodeBlock.of("$S", path)),
                        paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
                    ),
                    Stream.of(CodeBlock.of("created.id()"))
                )
                .collect(CodeBlock.joining(", "))

        );
  }

  @Override
  protected String methodName(@Nonnull final String entity) {
    return Messages.format("testDelete{}", CaseFormats.toPascalCase(entity));
  }

  @Override
  protected CodeBlock javaDoc(@Nonnull final ClassName outputClass) {
    return CodeBlock.of(
        """
        Tests deleting an existing {@link $T}.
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

}
