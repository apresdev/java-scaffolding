package dev.apres.scaffolding.rest.generator.operation.index;

import java.util.stream.Stream;
import javax.annotation.Nonnull;

import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;

import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.rest.generator.OpenApi;

/**
 * The OperationIndex is used to efficiently look up OpenAPI values from a given operation identifier.
 */
public interface OperationIndex extends Initializable {

  OpenAPI specification();

  String getPath(@Nonnull OpenApi.Operation operation);

  HandlerType getHandlerType(@Nonnull OpenApi.Operation operation);

  Operation getOperation(@Nonnull OpenApi.Operation operation);

  PathOperation getPathOperation(@Nonnull OpenApi.Operation operation);

  Stream<PathOperation> operations();

  record PathOperation(String path, Operation operation, HandlerType method) {}

}
