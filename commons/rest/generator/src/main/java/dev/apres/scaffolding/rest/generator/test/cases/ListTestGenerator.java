package dev.apres.scaffolding.rest.generator.test.cases;

import java.util.Objects;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.source.table.BaseOperationGenerator;
import dev.apres.scaffolding.rest.generator.test.models.ModelGenerator;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;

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

  @SuppressWarnings("rawtypes")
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

    // Generate the id provider.
    final CodeBlock idProvider;
    if (BaseOperationGenerator.isNaturalIdentifier(resolver, entity)) {
      final var schema = (Schema) BaseOperationGenerator.entitySchema(resolver, entity);
      Check.notNull(schema, "schema");
      Check.that(null != Objects.requireNonNull(schema).getProperties())
          .otherwise(() -> SimpleMessage.of("schema [{}] has no properties", entity));

      final var idSchema = (Schema) Objects.requireNonNull(schema).getProperties().get("id");
      // If the schema has a natural identifier, then create an idProvider that generates unique ids from the id schema.
      idProvider = CodeBlock.of(
          """
          // Create a unique id generator.
          final var idGenerator = $T.unique( () -> $L );

          // Have the id provider generate unique ids.
          final $T<$T, ?> idProvider = entity -> idGenerator.get()\
          """,
          // Create a unique id generator.
          Generate, modelGenerator.generateValue(context.processorContext(), "id", outputClass, idSchema),
          // Have the id provider generate unique ids.
          Function.class, inputClass
      );
    } else {
      // Otherwise, use the default (UUID generator) provider.
      idProvider = CodeBlock.of("final $T<$T, ?> idProvider = $T::defaultIdentifier", Function.class, inputClass, TableDbConnector.class);
    }

    // todo need to provide the proper identifier for entities with natural identifiers
    return CodeBlock.of(
        """
        $L
        $L;

        // Generate a collection of input items
        final var input = $T.rangeClosed(1, 10)
          .mapToObj( round ->
            $T.generate(generator)
          )
          .toList();

        // Clear the contents of the target collection.
        purgeCollection("", $T.class, collection );

        // Add each item directly to the database.
        input.forEach( item ->
          $T.assertDoesNotThrow(
            () -> createTableItem(
                "",
                $T.class,
                collection,
                $T.class,
                item,
                idProvider
            )
          )
        );

        """.trim(),

        tableKey,
        idProvider,

        // Generate a collection of input items
        IntStream.class,
        generatorClass(context, inputClass),

        // Clear the contents of the target collection.
        outputClass,

        // Add each item directly to the database.
        Assertions,
        outputClass,
        inputClass
    );
  }

}
