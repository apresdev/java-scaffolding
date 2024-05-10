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

/* default */ class CreateTestGenerator extends ActionTestGenerator {

  @Inject
    /* default */ CreateTestGenerator(
      @Nonnull final Resolver resolver,
      @Nonnull final ModelGenerator modelGenerator
  ) {
    super(Action.CREATE, resolver, modelGenerator);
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
        createResource(
            $T.format(
                $L
            ),
            $T.class,
            $T.generate(generator),
            get$LSchema()
        );
        """.trim(),
        Messages.class,
        Stream.concat(
                Stream.of(CodeBlock.of("$S", path)),
                paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
            )
            .collect(CodeBlock.joining(", ")),
        outputClass(context, entity),
        generatorClass(context, inputClass),
        entity
    );
  }

  @Override
  protected String methodName(@Nonnull final String entity) {
    return Messages.format("testCreate{}", CaseFormats.toPascalCase(entity));
  }

  @Override
  protected CodeBlock javaDoc(@Nonnull final ClassName outputClass) {
    return CodeBlock.of(
        """
        Tests creation of a new {@link $T}.
        """,
        outputClass
    );
  }

}
