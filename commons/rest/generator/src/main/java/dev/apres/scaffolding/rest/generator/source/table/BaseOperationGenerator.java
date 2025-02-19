package dev.apres.scaffolding.rest.generator.source.table;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;
import javax.lang.model.element.Modifier;

import com.google.common.base.Ascii;
import com.google.common.base.Splitter;
import com.google.re2j.Pattern;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.MethodSpec.Builder;
import com.squareup.javapoet.ParameterSpec;
import io.javalin.http.Context;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi.Operation;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.English;

@SuppressWarnings({ "rawtypes", "CPD-START", "PMD.ExcessiveImports" })
public abstract class BaseOperationGenerator implements OperationGenerator {

  private static final Pattern PATH_PARAMETER = Pattern.compile("^\\{.+\\}$");
  private static final String SCHEMA_LOCATION = "#/components/schemas";
  private static final String DEFAULT_IDENTIFIER = SCHEMA_LOCATION + "/EntityIdentifier";

  protected static final CodeBlock NEWLINE = CodeBlock.of("\n");
  @Nonnull
  private final OperationIndex operationIndex;
  @Nonnull
  private final Resolver resolver;
  @Nonnull
  private final Action action;

  public BaseOperationGenerator(
      @Nonnull final Action action,
      @Nonnull final OperationIndex operationIndex,
      @Nonnull final Resolver resolver
  ) {
    this.action = action;
    this.operationIndex = operationIndex;
    this.resolver = resolver;
  }

  @Override
  public Action action() {
    return this.action;
  }

  protected CodeBlock commentHeader(final String comment) {
    return CodeBlock.of(
        """
        // $L
        // $L
        // $L
        """,
        "/".repeat(144),
        comment,
        "/".repeat(144)
    );
  }

  protected Builder operationBuilder(
      @Nonnull final Operation operation
  ) {
    final var schema = getSchema(operation);
    final var op = this.operationIndex.getOperation(operation);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Initialize the method builder, start with building the collection table key (all table operations require this).
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var generated = MethodSpec.methodBuilder(operation.value())
        .addJavadoc(
            Messages.format(
                "{}\n\n<p>{}</p>\n\n@param context the HTTP execution context.",
                English.asSentence(
                    Optional.ofNullable(op.getSummary())
                        .orElse(op.getOperationId())
                ),
                English.asSentence(
                    Optional.ofNullable(op.getDescription())
                        .orElse(Messages.format("Invokes the {} operation.", op.getOperationId()))
                )
            )
        )
        .addParameter(
            ParameterSpec.builder(ClassName.get(Context.class), "context")
                .addAnnotation(Nonnull.class)
                .addModifiers(Modifier.FINAL)
                .build()
        );

    final var tableKey = TableKeyGenerator.generate(
        schema,
        collectionEntities(operation, schema),
        () -> CodeBlock.of("$T.get().tenant().get()", AuthContext.class),
        () -> CodeBlock.of("$T.get().user().get()", AuthContext.class),
        (entity) -> CodeBlock.of(
            "context.pathParam($S)",
            CaseFormats.toCamelCase(entity) + "Id"
        )
    );

    generated.addCode(commentHeader("Extract the collection key."));
    generated.addStatement(tableKey);

    return generated;
  }

  protected ClassName modelClassName(
      @Nonnull final OperationGeneratorContext context,
      @Nonnull final String name
  ) {
    return ClassName.get(
        context.packageName() + ".models",
        CaseFormats.toPascalCase(name)
    );
  }

  protected CodeBlock generateItemIdentifier(
      @Nonnull final Operation operation
  ) {
    final var schema = getSchema(operation);
    final var itemIdParameter = itemIdentifier(operation, schema);

    return Stream.of(
            commentHeader(
                Messages.format(
                    "Extract the {} identifier from the path.",
                    Ascii.toLowerCase(
                        CaseFormats.toTitleCase(operation.entity())
                    )
                )
            ),
            CodeBlock.of(
                "final var identifier = context.pathParam($S);",
                itemIdParameter
            ),
            NEWLINE

        )
        .collect(
            CodeBlock.joining("")
        );
  }

  @Nonnull
  protected boolean hasNaturalIdentifier(@Nonnull final Operation operation) {
    return isNaturalIdentifier(resolver, operation.entity());
  }

  private Schema getSchema(@Nonnull final Operation operation) {
    return resolver.resolve(
        new Schema().$ref(Messages.format("{}/{}", SCHEMA_LOCATION, operation.entity()))
    );
  }

  /**
   * Searches the path to find all path parameters that do not represent the item identifier.
   *
   * @param operation The OpenApi operation.
   * @param schema The schema for the current entity.
   * @return the stream of parameter names that do not match the current item identifier.
   */
  private Stream<String> collectionEntities(
      @Nonnull final Operation operation,
      @Nonnull final Schema schema
  ) {

    final var op = operationIndex.getOperation(operation);
    final var idSchema = getIdSchema(operation, schema);

    final List<Parameter> parameters = null != op.getParameters() ? op.getParameters() : List.of();
    return entityIdentifiersInPath(operation)
        .filter(id -> {
          final var parameter = lookupParameter(
              Objects.requireNonNull(parameters),
              id,
              () ->
                  Messages.format(
                      "could not find a parameter with the name {} in operation {}",
                      id,
                      operation.value()
                  )
          );

          return !idSchema.get$ref().equalsIgnoreCase(parameter.getSchema().get$ref())
                 || !parameter.getName().equalsIgnoreCase(operation.entity() + "Id");

        })
        .map(part -> part.substring(0, part.length() - 2));
  }

  /**
   * Searches the path to find the path parameter that represents the item identifier.
   *
   * @param operation The OpenApi operation.
   * @param schema The schema for the current entity.
   * @return the name of the parameter that matches the current item identifier.
   */
  private String itemIdentifier(
      @Nonnull final Operation operation,
      @Nonnull final Schema schema
  ) {

    final var op = Objects.requireNonNull(operationIndex.getOperation(operation));
    final var idSchema = getIdSchema(operation, schema);

    final var parameters = op.getParameters();
    Check.that(parameters != null)
        .otherwise(() -> SimpleMessage.of("operation {} was expected to have parameters", operation.value()));

    return entityIdentifiersInPath(operation)
        .filter(id -> {
          final var parameter = lookupParameter(
              Objects.requireNonNull(parameters),
              id,
              () -> Messages.format(
                  "could not find a parameter with the name {} in operation {}",
                  id,
                  operation.value()
              )
          );

          return idSchema.get$ref().equalsIgnoreCase(parameter.getSchema().get$ref());

        })
        .findAny()
        .orElseThrow(() -> new InvalidArgumentException(
            Messages.format(
                "could not find an item parameter in operation {} that matches {}",
                operation.value(),
                idSchema.get$ref()
            )
        ));

  }

  /**
   * Finds all path parameters that reference an entity identifier.
   *
   * @param operation The OpenApi operation.
   * @return the stream of path parameters that reference an entity identifier.
   */
  private Stream<String> entityIdentifiersInPath(
      @Nonnull final Operation operation
  ) {
    // TODO: This may be buggy, currently I'm assuming all id parameters have a schema that is $ref: "#/components/schemas/<Entity>Identifier"
    // TODO: This may be buggy, currently I'm assuming each <Entity>Identifier can only occur once as a path parameter, and the one matching the
    //  entity schema MUST be the item identifier.
    return StreamSupport.stream(Splitter.on('/').split(operationIndex.getPath(operation)).spliterator(), false)
        .filter(part -> PATH_PARAMETER.matcher(part).matches())
        .map(part -> part.substring(1, part.length() - 1))
        .filter(part -> part.endsWith("Id"));
  }

  /**
   * Looks up an OpenAPI parameter based on a parameter name.  For example if the path contains {itemId}, then it looks up a parameter where
   * parameter.name === "itemId".
   *
   * @param parameters The collection of parameters.
   * @param name The parameter name to lookup.
   * @return the parameter with the matching name.
   * @throws InvalidArgumentException if the parameter was not found.
   */
  @Nonnull
  private Parameter lookupParameter(
      @Nonnull final List<Parameter> parameters,
      @Nonnull final String name,
      @Nonnull final Supplier<String> notFound
  ) {
    return parameters.stream()
        .map(resolver::resolve)
        .filter(Objects::nonNull)
        .filter(param -> name.equalsIgnoreCase(param.getName()))
        .findAny()
        .orElseThrow(() -> new InvalidArgumentException(notFound.get()));
  }

  public static boolean isNaturalIdentifier(final Resolver resolver, final String entity) {
    final Schema<?> schema;
    try {
      schema = resolver.resolve(new Schema<>().$ref(Messages.format("{}/{}Identifier", SCHEMA_LOCATION, CaseFormats.toPascalCase(entity))));
    } catch (InvalidArgumentException e) {
      // ignore
      return false;
    }
    String ref = schema.get$ref();
    return !DEFAULT_IDENTIFIER.equals(ref);
  }

  public static Schema entitySchema(final Resolver resolver, final String entity) {
    return resolver.resolve(new Schema<>().$ref(Messages.format("{}/{}", SCHEMA_LOCATION, CaseFormats.toPascalCase(entity))));
  }

  /**
   * Returns the schema for the identifier property of the given entity schema.
   *
   * @param operation The OpenApi operation.
   * @param schema The schema for the current entity.
   * @return the schema for the identifier property of the given entity schema.
   */
  @Nonnull
  protected static Schema getIdSchema(@Nonnull final Operation operation, @Nonnull final Schema schema) {
    // TODO: This may be buggy, currently I'm assuming all entity schemas have an id parameter who's schema is $ref:
    //  "#/components/schemas/<Entity>Identifier"
    final var idSchema = (Schema) schema.getProperties().get("id");
    Check.notNull(idSchema, "id schema");

    Check.that(idSchema.get$ref() != null)
        .otherwise(
            () -> SimpleMessage.of("encountered id schema with no $ref for operation {}", operation.value())
        );

    return idSchema;
  }

}
