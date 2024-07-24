package dev.apres.scaffolding.rest.generator.operation.matchers;

import static dev.apres.scaffolding.rest.generator.operation.matchers.BaseOperationMatcher.CONTENT_TYPE_JSON;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import io.javalin.http.HttpStatus;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.util.CaseFormats;
import dev.apres.scaffolding.util.English;

public interface TestOpenApi {

  @SuppressWarnings("unchecked")
  default OpenAPI mockOpenApi(@Nonnull final Consumer<OpenAPI>... options) {
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Initialize the specification.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final OpenAPI specification = new OpenAPI();
    final Components components = new Components();
    specification.components(components);
    specification.paths(new Paths());

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Add the standard response components.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    components.addResponses("NoContent", noContent());

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Apply the options.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    Arrays.stream(options).forEach(option -> option.accept(specification));

    return specification;
  }

  @SuppressWarnings("rawtypes")
  default Consumer<OpenAPI> withCrud(@Nonnull final String entity, @Nonnull final Schema schema) {
    return specification -> {
      final Components components = specification.getComponents();

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the entity schemas.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addSchemas(CaseFormats.toPascalCase(entity), schema);
      components.addSchemas(CaseFormats.toPascalCase(entity) + "Input", schema);
      components.addSchemas(entityIdentifier(entity), stringSchema("uuid"));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the response schemas.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      Stream.of(Action.LIST)
          .forEach(action -> components
              .addSchemas(
                  actionEntityResponse(action, entity),
                  apiSuccess(
                      arraySchema(
                          refSchema(CaseFormats.toPascalCase(entity))
                      )
                  )
              )
          );

      Stream.of(Action.CREATE, Action.RETRIEVE, Action.UPDATE)
          .forEach(action -> components
              .addSchemas(
                  actionEntityResponse(action, entity),
                  apiSuccess(
                      refSchema(CaseFormats.toPascalCase(entity))
                  )
              ));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the parameters components.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addParameters(entityIdParameter(entity), idParameter(entity));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the requestBodies components.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      Stream.of(Action.CREATE, Action.UPDATE)
          .forEach(action -> components
              .addRequestBodies(actionEntityRequest(action, entity), requestBody(entity)));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the response components.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      Stream.of(Action.values())
          .filter(action -> !Action.QUERY.equals(action) && !Action.UPSERT.equals(action))
          .forEach(action -> components
              .addResponses(actionEntityResponse(action, entity), apiResponse(action, entity)));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the paths.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final PathItem containerOperations = pathItem(containerPath(entity), specification);
      final PathItem itemOperations = pathItem(itemPath(entity), specification);

      containerOperations.get(list(entity));
      containerOperations.post(create(entity));
      itemOperations.get(retrieve(entity));
      itemOperations.put(update(entity));
      itemOperations.delete(delete(entity));
    };
  }

  @SuppressWarnings("rawtypes")
  default Consumer<OpenAPI> withUpsert(@Nonnull final String entity, @Nonnull final Schema schema) {
    return specification -> {
      final Components components = specification.getComponents();

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the entity schemas.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addSchemas(CaseFormats.toPascalCase(entity), schema);
      components.addSchemas(CaseFormats.toPascalCase(entity) + "Input", schema);
      components.addSchemas(entityIdentifier(entity), stringSchema("uuid"));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the response schemas.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addSchemas(
          actionEntityResponse(Action.UPSERT, entity),
          apiSuccess(
              arraySchema(
                  refSchema(CaseFormats.toPascalCase(entity))
              )
          )
      );

      components.addSchemas(
          actionEntityResponse(Action.UPSERT, entity),
          apiSuccess(
              refSchema(CaseFormats.toPascalCase(entity))
          )
      );

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the parameters components.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addParameters(entityIdParameter(entity), idParameter(entity));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the requestBodies components.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addRequestBodies(actionEntityRequest(Action.UPSERT, entity), requestBody(entity));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the response components.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      components.addResponses(actionEntityResponse(Action.UPSERT, entity), apiResponse(Action.UPSERT, entity));

      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      // Add the paths.
      // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      final PathItem itemOperations = pathItem(itemPath(entity), specification);

      itemOperations.put(upsert(entity));
    };
  }

  default Consumer<OpenAPI> withSchema(@Nonnull final String name, @Nonnull final Schema schema) {
    return (OpenAPI specification) -> specification.getComponents().addSchemas(name, schema);
  }

  default Consumer<OpenAPI> withOperation(@Nonnull final String path, @Nonnull final HttpMethod method, @Nonnull final Operation operation) {
    return (OpenAPI specification) -> pathItem(path, specification).operation(method, operation);
  }

  default PathItem pathItem(@Nonnull final String path, @Nonnull final OpenAPI specification) {
    return specification.getPaths().computeIfAbsent(path, (String key) -> new PathItem());
  }

  default Operation list(@Nonnull final String entity) {
    final Operation operation = new Operation();
    final ApiResponses responses = new ApiResponses();

    operation.operationId(Messages.format("list{}", CaseFormats.toPascalCase(entity)));
    operation.responses(responses);
    responses.addApiResponse("200", refApiResponse(actionEntityResponse(Action.LIST, entity)));

    return operation;
  }

  default Operation create(@Nonnull final String entity) {
    final Operation operation = new Operation();
    final ApiResponses responses = new ApiResponses();

    operation.operationId(Messages.format("create{}", CaseFormats.toPascalCase(entity)));
    operation.requestBody(refRequestBodies(actionEntityRequest(Action.CREATE, entity)));
    operation.responses(responses);
    responses.addApiResponse("201", refApiResponse(actionEntityResponse(Action.CREATE, entity)));

    return operation;
  }

  default Operation retrieve(@Nonnull final String entity) {
    final Operation operation = new Operation();
    final ApiResponses responses = new ApiResponses();

    operation.operationId(Messages.format("retrieve{}", CaseFormats.toPascalCase(entity)));
    operation.parameters(List.of(refParameter(entityIdParameter(entity))));
    operation.requestBody(refRequestBodies(actionEntityRequest(Action.RETRIEVE, entity)));
    operation.responses(responses);
    responses.addApiResponse("200", refApiResponse(actionEntityResponse(Action.RETRIEVE, entity)));

    return operation;
  }

  default Operation update(@Nonnull final String entity) {
    final Operation operation = new Operation();
    final ApiResponses responses = new ApiResponses();

    operation.operationId(Messages.format("update{}", CaseFormats.toPascalCase(entity)));
    operation.parameters(List.of(refParameter(entityIdParameter(entity))));
    operation.requestBody(refRequestBodies(actionEntityRequest(Action.UPDATE, entity)));
    operation.responses(responses);
    responses.addApiResponse("200", refApiResponse(actionEntityResponse(Action.UPDATE, entity)));

    return operation;
  }

  default Operation delete(@Nonnull final String entity) {
    final Operation operation = new Operation();
    final ApiResponses responses = new ApiResponses();

    operation.operationId(Messages.format("delete{}", CaseFormats.toPascalCase(entity)));
    operation.parameters(List.of(refParameter(entityIdParameter(entity))));
    operation.requestBody(refRequestBodies(actionEntityRequest(Action.DELETE, entity)));
    operation.responses(responses);
    responses.addApiResponse("204", refApiResponse("NoContent"));

    return operation;
  }

  default Operation upsert(@Nonnull final String entity) {
    final Operation operation = new Operation();
    final ApiResponses responses = new ApiResponses();

    operation.operationId(Messages.format("upsert{}", CaseFormats.toPascalCase(entity)));
    operation.parameters(List.of(refParameter(entityIdParameter(entity))));
    operation.requestBody(refRequestBodies(actionEntityRequest(Action.UPSERT, entity)));
    operation.responses(responses);
    responses.addApiResponse("200", refApiResponse(actionEntityResponse(Action.UPSERT, entity)));

    return operation;
  }

  default String containerPath(@Nonnull final String entity) {
    return Messages.format(
        "/{}",
        CaseFormats.toKebabCase(
            English.pluralize(entity)
        )
    );
  }

  default String itemPath(@Nonnull final String entity) {
    return containerPath(entity) + "/{" + entityId(entity) + "}";
  }

  default String actionEntityRequest(
      @Nonnull final Action action, @Nonnull final String entity
  ) {
    return CaseFormats.toPascalCase(
        Messages.format(
            "{}{}Request",
            CaseFormats.toPascalCase(action.name()),
            CaseFormats.toPascalCase(entity)
        )
    );
  }

  default String actionEntityResponse(
      @Nonnull final Action action, @Nonnull final String entity
  ) {
    return CaseFormats.toPascalCase(
        Messages.format(
            "{}{}Response",
            CaseFormats.toPascalCase(action.name()),
            CaseFormats.toPascalCase(entity)
        )
    );
  }

  default String entityId(@Nonnull final String entity) {
    return Messages.format("{}Id", CaseFormats.toCamelCase(entity));
  }

  default String entityIdentifier(@Nonnull final String entity) {
    return Messages.format("{}Identifier", CaseFormats.toPascalCase(entity));
  }

  default String entityIdParameter(@Nonnull final String entity) {
    return Messages.format("{}IdParameter", CaseFormats.toPascalCase(entity));
  }

  default Parameter idParameter(@Nonnull final String entity) {
    final Parameter parameter = new Parameter();

    parameter.name(entityId(entity));
    parameter.in("path");
    parameter.required(true);
    parameter.schema(
        refSchema(
            entityIdentifier(entity)
        )
    );

    return parameter;
  }

  default ApiResponse apiResponse(@Nonnull final Action action, @Nonnull final String entity) {
    final ApiResponse response = new ApiResponse();
    final Content content = new Content();
    final MediaType mediaType = new MediaType();

    mediaType.schema(refSchema(actionEntityResponse(action, entity)));
    content.addMediaType("application/json", mediaType);
    response.content(content);

    return response;
  }

  default ApiResponse noContent() {
    final ApiResponse response = new ApiResponse();
    response.description("No content");
    return response;
  }

  default <T> Schema<T> apiSuccess(@Nonnull final Schema<T> data) {
    final Schema<T> schema = new Schema<>();
    schema.type("object");
    schema.addProperty("status", stringSchema());
    schema.addProperty("data", data);

    return schema;
  }

  default RequestBody requestBody(@Nonnull final String entity) {
    return requestBody(refSchema(CaseFormats.toPascalCase(entity) + "Input"));
  }

  default <T> RequestBody requestBody(@Nonnull final Schema<T> content) {
    return new RequestBody()
        .content(
            new Content()
                .addMediaType(
                    CONTENT_TYPE_JSON,
                    new MediaType()
                        .schema(
                            content
                        )
                )
        );
  }

  default <T> ApiResponses responses(final HttpStatus statusCode, @Nonnull final Schema<T> data) {
    return new ApiResponses()
        .addApiResponse(
            Integer.toString(statusCode.getCode()),
            new ApiResponse()
                .content(
                    new Content()
                        .addMediaType(
                            CONTENT_TYPE_JSON,
                            new MediaType()
                                .schema(apiSuccess(data))
                        )
                )
        );
  }

  default Schema<String> stringSchema() {
    final Schema<String> schema = new Schema<>();
    schema.type("string");
    return schema;
  }

  default Schema<String> stringSchema(@Nonnull final String format) {
    final Schema<String> schema = stringSchema();
    schema.format(format);
    return schema;
  }

  default <T> Schema<T> refSchema(@Nonnull final String name) {
    final Schema<T> schema = new Schema<>();
    schema.set$ref(Messages.format("#/components/schemas/{}", name));
    return schema;
  }

  default Parameter refParameter(@Nonnull final String name) {
    final Parameter requestBody = new Parameter();
    requestBody.set$ref(Messages.format("#/components/parameter/{}", name));
    return requestBody;
  }

  default RequestBody refRequestBodies(@Nonnull final String name) {
    final RequestBody requestBody = new RequestBody();
    requestBody.set$ref(Messages.format("#/components/requestBodies/{}", name));
    return requestBody;
  }

  default ApiResponse refApiResponse(@Nonnull final String name) {
    final ApiResponse apiResponse = new ApiResponse();
    apiResponse.set$ref(Messages.format("#/components/responses/{}", name));
    return apiResponse;
  }

  default <T> Schema<T[]> arraySchema(@Nonnull final Schema<T> items) {
    final Schema<T[]> schema = new Schema<>();
    schema.type("array");
    schema.items(items);
    return schema;
  }

}
