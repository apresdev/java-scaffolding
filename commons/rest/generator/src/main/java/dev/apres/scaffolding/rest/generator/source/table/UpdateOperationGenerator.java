package dev.apres.scaffolding.rest.generator.source.table;

import javax.annotation.Nonnull;
import javax.inject.Inject;

import com.google.common.base.Ascii;
import com.squareup.javapoet.MethodSpec;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.util.CaseFormats;

@SuppressWarnings("CPD-START")
/* default */ class UpdateOperationGenerator extends BaseOperationGenerator {

  @Inject
    /* default */ UpdateOperationGenerator(
      @Nonnull final OperationIndex operationIndex,
      @Nonnull final Resolver resolver
  ) {
    super(Action.UPDATE, operationIndex, resolver);
  }

  @Override
  public MethodSpec generate(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final OpenApi.Operation operation
  ) {
    final var outputClass = modelClassName(context, operation.entity());
    final var inputClass = modelClassName(context, operation.entity() + "Input");

    return operationBuilder(operation)
        .addCode(generateItemIdentifier(operation))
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
        )
        .addCode(
            commentHeader(
                Messages.format(
                    "Update the {} it the table.",
                    Ascii.toLowerCase(
                        CaseFormats.toTitleCase(operation.entity())
                    )
                )
            )
        )
        .addStatement(
            "update(context, $T.class, identifier, collection, $T.class, item)",
            outputClass,
            inputClass
        )
        .addCode(NEWLINE)
        .build();

  }

}
