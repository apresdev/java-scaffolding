package dev.apres.scaffolding.rest.generator.source.table;

import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import com.google.common.base.Ascii;
import com.squareup.javapoet.MethodSpec;

import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.util.CaseFormats;

/* default */ class CreateOperationGenerator extends BaseOperationGenerator {

  @Inject
    /* default */ CreateOperationGenerator(
      @Nonnull final OperationIndex operationIndex,
      @Nonnull final Resolver resolver
  ) {
    super(Action.CREATE, operationIndex, resolver);
  }

  @Override
  public MethodSpec generate(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final OpenApi.Operation operation
  ) {
    final var outputClass = modelClassName(context, operation.entity());
    final var inputClass = modelClassName(context, operation.entity() + "Input");

    var builder = operationBuilder(operation)
        .addCode(
            commentHeader(
                Messages.format(
                    "Extract the {} from the request body.",
                    Ascii.toLowerCase(
                        CaseFormats.toTitleCase(operation.entity())
                    )
                )
            )
        )
        .addStatement(
            "final var item = context.bodyAsClass($T.class)",
            inputClass
        );
    if (hasNaturalIdentifier(operation)) {
      builder.addCode(generateItemIdentifier(operation))
          .addStatement("final $T<$T, ?> idProvider = entity -> identifier", Function.class, inputClass);
    } else {
      builder.addStatement("final $T<$T, ?> idProvider = $T::defaultIdentifier", Function.class, inputClass, TableDbConnector.class);
    }
    return builder
        .addCode(
            commentHeader(
                Messages.format(
                    "Create a new {} in the table.",
                    Ascii.toLowerCase(
                        CaseFormats.toTitleCase(operation.entity())
                    )
                )
            )
        )
        .addStatement(
            "create(context, $T.class, collection, $T.class, item, idProvider)",
            outputClass,
            inputClass
        )
        .addCode(NEWLINE)
        .build();

  }

}
