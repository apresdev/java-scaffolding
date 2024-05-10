package dev.apres.scaffolding.rest.generator.source.table;

import java.util.Optional;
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
import dev.apres.scaffolding.util.English;

/* default */ class ListOperationGenerator extends BaseOperationGenerator {

  @Inject
    /* default */ ListOperationGenerator(
      @Nonnull final OperationIndex operationIndex,
      @Nonnull final Resolver resolver
  ) {
    super(Action.LIST, operationIndex, resolver);
  }

  @Override
  public MethodSpec generate(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final OpenApi.Operation operation
  ) {
    final var outputClass = modelClassName(context, operation.entity());

    return operationBuilder(operation)
        .addCode(commentHeader("Extract the optional limit and offset query parameters."))
        .addStatement(
            "final var limit = $T.ofNullable(context.queryParam($S)).map($T::parseInt).orElse(null)",
            Optional.class, "limit", Integer.class
        )
        .addStatement(
            "final var offset = $T.ofNullable(context.queryParam($S)).map($T::parseInt).orElse(null)",
            Optional.class, "offset", Integer.class
        )
        .addCode(
            commentHeader(
                Messages.format(
                    "List the {} in the table.",
                    English.pluralize(
                        Ascii.toLowerCase(
                            CaseFormats.toTitleCase(operation.entity())
                        )
                    )
                )
            )
        )
        .addStatement(
            "list(context, $T.class, collection, limit, offset)",
            outputClass
        )
        .addCode(NEWLINE)
        .build();

  }

}
