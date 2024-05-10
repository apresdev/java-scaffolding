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

/* default */ class RetrieveOperationGenerator extends BaseOperationGenerator {

  @Inject
    /* default */ RetrieveOperationGenerator(
      @Nonnull final OperationIndex operationIndex,
      @Nonnull final Resolver resolver
  ) {
    super(Action.RETRIEVE, operationIndex, resolver);
  }

  @Override
  public MethodSpec generate(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final OpenApi.Operation operation
  ) {
    final var outputClass = modelClassName(context, operation.entity());

    return operationBuilder(operation)
        .addCode(generateItemIdentifier(operation))
        .addCode(
            commentHeader(
                Messages.format(
                    "Retrieve the {} from the table.",
                    Ascii.toLowerCase(
                        CaseFormats.toTitleCase(operation.entity())
                    )
                )
            )
        )
        .addStatement(
            "retrieve(context, $T.class, identifier, collection)",
            outputClass
        )
        .addCode(NEWLINE)
        .build();

  }

}
