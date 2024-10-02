package dev.apres.scaffolding.rest.generator.test.cases;

import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;

import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.test.models.ModelGenerator;
import dev.apres.scaffolding.util.CaseFormats;

/* default */ class ListTestGenerator extends ActionTestGenerator {

  @Inject
    /* default */ ListTestGenerator(
      @Nonnull final Resolver resolver,
      @Nonnull final ModelGenerator modelGenerator
  ) {
    super(Action.LIST, resolver, modelGenerator);
  }

  @Override
  protected CodeBlock testHarness(
      @Nonnull final TestGeneratorContext context,
      @Nonnull final PathOperation operation,
      @Nonnull final String entity,
      @Nonnull final ClassName outputClass,
      @Nonnull final ClassName inputClass
  ) {
    final var paramIds = extractPathParameters(operation.path());
    final var path = convertPathToMessageFormat(operation.path());

    return CodeBlock.of(
        """
        // Next, list the items from the collection
        final var output = listResource(
          $T.format(
            $L
          ),
          $T.class,
          get$LSchema()
        );
        """.trim(),
        Messages.class,
        Stream.concat(
                Stream.of(CodeBlock.of("$S", path)),
                paramIds.stream().map(paramId -> CodeBlock.of("$L", paramId))
            )
            .collect(CodeBlock.joining(", ")),
        outputClass,
        entity
    );
  }

  @Override
  protected String methodName(@Nonnull final String entity) {
    return Messages.format("testList{}", CaseFormats.toPascalCase(entity));
  }

  @Override
  protected CodeBlock javaDoc(@Nonnull final ClassName outputClass) {
    return CodeBlock.of(
        """
        Tests listing a collection of {@link $T}.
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

    final var paramIds = extractPathParameters(operation.path());

    // Add the code to generate the table key
    final var tableKey = generateTableKey(context, entity, paramIds);

    // todo need to provide the proper identifier for entities with natural identifiers
    return CodeBlock.of(
        """
        $L

        // Generate a collection of input items
        final var input = $T.rangeClosed(1, 10)
          .mapToObj( round ->
            $T.generate(generator)
          )
          .toList();

        // Add each item directly to the database.
        input.forEach( item ->
          $T.assertDoesNotThrow(
            () -> createTableItem(
                "",
                $T.class,
                collection,
                $T.class,
                item,
                $T::defaultIdentifier
            )
          )
        );

        """.trim(),

        tableKey,

        // Generate a collection of input items
        IntStream.class,
        generatorClass(context, inputClass),

        // Add each item directly to the database.
        Assertions,
        outputClass,
        inputClass,
        TableDbConnector.class
    );
  }

}
