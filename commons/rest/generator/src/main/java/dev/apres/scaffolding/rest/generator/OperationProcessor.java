package dev.apres.scaffolding.rest.generator;

import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import javax.lang.model.element.TypeElement;
import javax.tools.FileObject;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.squareup.javapoet.ClassName;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.ProcessorException;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint.Type;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.util.Check;

@SuppressWarnings("PMD.ExcessiveImports")
    /* default */ class OperationProcessor {

  // todo add validation for input parameters

  private static final String DATA_KEY = "data";
  private static final Map<HandlerType, Function<PathItem, Operation>> METHODS = Map.of(
      HandlerType.GET, PathItem::getGet,
      HandlerType.POST, PathItem::getPost
  );
  private final ProcessorContext context;
  private final OperationSchemaProcessor schemaProcessor;

  /* default */ OperationProcessor(final ProcessorContext context) {
    super();
    this.context = context;
    schemaProcessor = new OperationSchemaProcessor(context);
  }

  /* default */ void process(final TypeElement type) {
    final var processedType = new ProcessedType<>(type, OpenApi.class);
    final var annotation = processedType.annotation();

    final var specFile = context.projectPath().resolve(annotation.spec()).toAbsolutePath().toFile();
    final var generatorComponent = DaggerGeneratorComponent.builder().build();
    generatorComponent.fullyResolvedApi().configure(specFile);
    generatorComponent.unresolvedApi().configure(specFile);

    final OpenAPI api = generatorComponent.fullyResolvedApi().get();

    // index the operations by ID
    final Map<String, PathOperation> operations = pathsByOperationId(api.getPaths());

    final DaggerModuleProcessor daggerModule = new DaggerModuleProcessor(processedType);
    final EndpointProcessor endpoint = new EndpointProcessor(processedType);

    processOperations(processedType, daggerModule, endpoint, operations, annotation);

    // TODO: Should these just be separate AbstractProcessors?
    // Run all generators
    generatorComponent.generators()
        .forEach(generator -> generator.process(context, processedType, type, annotation, daggerModule));

    final String reportEndpoint = annotation.reportEndpoint();
    if (!reportEndpoint.isBlank()) {
      final PathOperation operation = operations.get(annotation.reportEndpoint());
      Check.that(operation != null)
          .otherwise(() -> SimpleMessage.of("Missing operation '{}' for generic report", reportEndpoint));
      processReports(processedType, daggerModule, endpoint, operation, annotation);
    }

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, endpoint.generated(), endpoint.name(), processedType);
    JavaPoet.writeGenerated(context.filer(), context::info, context::error, daggerModule.generated(), daggerModule.name(), processedType);
  }

  private void processOperations(
      final ProcessedType<OpenApi> processedType,
      final DaggerModuleProcessor daggerModule,
      final EndpointProcessor endpoint,
      final Map<String, PathOperation> operations,
      final OpenApi annotation
  ) {
    // for each operation to implement
    for (final OpenApi.Operation operation : annotation.operations()) {
      final String operationId = operation.value();
      final PathOperation pathOperation = operations.get(operationId);
      Check.that(pathOperation != null)
          .otherwise(() -> SimpleMessage.of("Missing operation ID: {}", operationId));
      // find the schema of the response
      final Schema<?> schema = operationSchema(operation, pathOperation);
      // generate a model object matching the JSON schema
      final DataSchema dataSchema = dataSchema(schema, operationId);
      final ClassName model = schemaProcessor.process(processedType, operation, dataSchema.schema());
      // generate the endpoint implementation
      endpoint.process(operationId, model, dataSchema.type());
      // map the endpoint path to the implementation in the dagger module
      daggerModule.process(operation, pathOperation.path(), endpoint.name(), pathOperation.method());
    }
  }

  @SuppressWarnings("PMD.GuardLogStatement")
  private void processReports(
      final ProcessedType<OpenApi> processedType,
      final DaggerModuleProcessor daggerModule,
      final EndpointProcessor endpoint,
      final PathOperation operation,
      final OpenApi annotation
  ) {
    // map the endpoint path to the implementation in the dagger module
    daggerModule.addReportEndpoint(operation.path(), endpoint.name(), operation.operation().getParameters().get(0).getName());

    final Map<String, JsonNode> reportsColumns = Maps.newHashMap();
    // for each generic report
    for (final OpenApi.Operation report : annotation.reports()) {
      final String reportId = report.value();
      final MediaType response = operationResponse(report, operation);
      final Example example = response.getExamples().get(reportId);
      Check.that(example != null)
          .otherwise(() -> SimpleMessage.of("Missing example response for report {}", reportId));
      final Object value = example.getValue();
      Check.that(value instanceof ObjectNode)
          .otherwise(() -> SimpleMessage.of("Example value for {} is not a JSON object", reportId));
      final JsonNode metadata = ((ObjectNode) value).get("metadata");
      Check.that(metadata != null)
          .otherwise(() -> SimpleMessage.of("Example response for report {} does not define metadata", reportId));
      final JsonNode columns = metadata.get("columns");
      Check.that(columns instanceof ArrayNode)
          .otherwise(() -> SimpleMessage.of("Example response for report {} does not define metadata columns", reportId));

      reportsColumns.put(reportId, columns);
    }

    final FileObject reportsMetadata = context.createResource(
        processedType.name().packageName(),
        Messages.format("_{}_reports_metadata.yaml", processedType.name().simpleName()).replace("__", "_"),
        processedType.type()
    );
    final Serde yaml = context.singleton(YamlComponent.SINGLETON_NAME, () -> DaggerYamlComponent.create().serde());
    try {
      yaml.serialize(reportsColumns).writeTo(IoSuppliers.from(reportsMetadata.openOutputStream()));
    } catch (final IOException e) {
      context.error(SimpleMessage.of("Error writing resource file with generic reports metadata: {}", e.getMessage()));
    }
  }

  private MediaType operationResponse(final OpenApi.Operation operation, final PathOperation pathOperation) {
    final var response = pathOperation.operation()
        .getResponses()
        .get(operation.response());
    Check.that(response != null)
        .otherwise(() -> SimpleMessage.of("Missing response status {} for {}", operation.response(), operation.value()));
    final var content = response.getContent()
        .get(operation.contentType());
    Check.that(content != null)
        .otherwise(() -> SimpleMessage.of("Missing response content-type {} for {}", operation.contentType(), operation.value()));
    return content;
  }

  private Schema<?> operationSchema(final OpenApi.Operation operation, final PathOperation pathOperation) {
    return operationResponse(operation, pathOperation).getSchema();
  }

  private Map<String, PathOperation> pathsByOperationId(final Map<String, PathItem> paths) {
    final ImmutableMap.Builder<String, PathOperation> byOperation = ImmutableMap.builder();
    for (final Entry<String, PathItem> entry : paths.entrySet()) {
      final String path = entry.getKey();
      final PathItem pathItem = entry.getValue();
      for (final Entry<HandlerType, Function<PathItem, Operation>> method : METHODS.entrySet()) {
        final Operation operation = method.getValue().apply(pathItem);
        if (operation != null) {
          byOperation.put(operation.getOperationId(), new PathOperation(path, operation, method.getKey()));
        }
      }
    }
    return byOperation.build();
  }

  private DataSchema dataSchema(final Schema<?> schema, final String operation) {
    final Schema<?> data = schema.getProperties().get(DATA_KEY);
    Check.that(data != null)
        .otherwise(() -> SimpleMessage.of("Missing 'data' payload in response for {}", operation));
    final String jsonType = data.getType();
    final Schema<?> properties;
    final Type type;
    if (JsonSchemaToJava.OBJECT_TYPE.equals(jsonType)) {
      properties = data;
      type = Type.GET;
    } else if (JsonSchemaToJava.ARRAY_TYPE.equals(jsonType) && data.getItems() != null) {
      properties = data.getItems();
      type = Type.LIST;
    } else {
      throw new ProcessorException(SimpleMessage.of(
          "Unsupported JSON type '{}' for the 'data' payload of {}. Expecting 'object' or 'array'",
          jsonType,
          operation
      ));
    }
    return new DataSchema(properties, type);
  }

  private record PathOperation(String path, Operation operation, HandlerType method) {}

  private record DataSchema(Schema<?> schema, Type type) {}

}
