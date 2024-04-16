package dev.apres.scaffolding.rest.generator;

import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import javax.lang.model.element.TypeElement;

import com.google.common.collect.ImmutableMap;
import com.squareup.javapoet.ClassName;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.annotproc.ProcessorException;
import dev.apres.scaffolding.generator.java.JavaPoet;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.javalin.data.QueryEndpoint.Type;
import dev.apres.scaffolding.util.Check;

/* default */ class OperationProcessor {

  // todo add validation for input parameters

  private static final String DATA_KEY = "data";
  private static final Map<HandlerType, Function<PathItem, Operation>> METHODS = Map.of(
      HandlerType.GET, PathItem::getGet,
      HandlerType.POST, PathItem::getPost
  );
  private final ProcessorContext context;
  private final OperationSchemaProcessor schemaProcessor;
  private final ParseOptions options;

  /* default */ OperationProcessor(ProcessorContext context) {
    super();
    this.context = context;
    schemaProcessor = new OperationSchemaProcessor(context);
    options = new ParseOptions();
    options.setResolve(true);
    options.setResolveFully(true);
  }

  /* default */ void process(TypeElement type) {
    ProcessedType<OpenApi> processedType = new ProcessedType<>(type, OpenApi.class);
    OpenApi annotation = processedType.annotation();
    // parse the OpenAPI spec
    OpenAPI api = new OpenAPIV3Parser().read(context.projectPath().resolve(annotation.spec()).toAbsolutePath().toString(), null, options);
    // index the operations by ID
    Map<String, PathOperation> operations = pathsByOperationId(api.getPaths());

    DaggerModuleProcessor daggerModule = new DaggerModuleProcessor(processedType);
    EndpointProcessor endpoint = new EndpointProcessor(processedType);

    // for each operation to implement
    for (OpenApi.Operation operation : annotation.operations()) {
      String operationId = operation.value();
      PathOperation pathOperation = operations.get(operationId);
      Check.that(pathOperation != null)
          .otherwise(() -> SimpleMessage.of("Missing operation ID: {}", operationId));
      // find the schema of the response
      Schema<?> schema = operationSchema(operation, pathOperation);
      // generate a model object matching the JSON schema
      DataSchema dataSchema = dataSchema(schema, operationId);
      ClassName model = schemaProcessor.process(processedType, operation, dataSchema.schema());
      // generate the endpoint implementation
      endpoint.process(operationId, model, dataSchema.type(), pathOperation.operation().getParameters());
      // map the endpoint path to the implementation in the dagger module
      daggerModule.process(operation, pathOperation.path(), endpoint.name(), pathOperation.method());
    }

    JavaPoet.writeGenerated(context.filer(), context::info, context::error, endpoint.generated(), endpoint.name(), processedType);
    JavaPoet.writeGenerated(context.filer(), context::info, context::error, daggerModule.generated(), daggerModule.name(), processedType);
  }

  private Schema<?> operationSchema(OpenApi.Operation operation, PathOperation pathOperation) {
    var response = pathOperation.operation()
        .getResponses()
        .get(operation.response());
    Check.that(response != null)
        .otherwise(() -> SimpleMessage.of("Missing response status {} for {}", operation.response(), operation.value()));
    var content = response.getContent()
        .get(operation.contentType());
    Check.that(content != null)
        .otherwise(() -> SimpleMessage.of("Missing response content-type {} for {}", operation.contentType(), operation.value()));
    return content.getSchema();
  }

  private Map<String, PathOperation> pathsByOperationId(Map<String, PathItem> paths) {
    ImmutableMap.Builder<String, PathOperation> byOperation = ImmutableMap.builder();
    for (Entry<String, PathItem> entry : paths.entrySet()) {
      String path = entry.getKey();
      PathItem pathItem = entry.getValue();
      for (Entry<HandlerType, Function<PathItem, Operation>> method : METHODS.entrySet()) {
        Operation operation = method.getValue().apply(pathItem);
        if (operation != null) {
          byOperation.put(operation.getOperationId(), new PathOperation(path, operation, method.getKey()));
        }
      }
    }
    return byOperation.build();
  }

  private DataSchema dataSchema(Schema<?> schema, String operation) {
    Schema<?> data = schema.getProperties().get(DATA_KEY);
    Check.that(data != null)
        .otherwise(() -> SimpleMessage.of("Missing 'data' payload in response for {}", operation));
    String jsonType = data.getType();
    Schema<?> properties;
    Type type;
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
