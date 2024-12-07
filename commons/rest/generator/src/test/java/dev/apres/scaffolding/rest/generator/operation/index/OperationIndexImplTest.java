package dev.apres.scaffolding.rest.generator.operation.index;

import static org.mockito.Mockito.mock;

import java.util.stream.Collectors;

import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.operation.matchers.TestOpenApi;
import dev.apres.scaffolding.rest.generator.operation.matchers.TestOpenApiOperationAnnotations;

class OperationIndexImplTest implements TestOpenApi, TestOpenApiOperationAnnotations, TestOpenApiProvider {

  OpenAPI crud = mockOpenApi(
      withCrud("Entity", stringSchema())
  );

  OpenApi.Operation listOperation = mockOperation("listEntity", Action.LIST, "Entity");
  OpenApi.Operation createOperation = mockOperation("createEntity", Action.CREATE, "Entity");
  OpenApi.Operation retrieveOperation = mockOperation("retrieveEntity", Action.RETRIEVE, "Entity");
  OpenApi.Operation updateOperation = mockOperation("updateEntity", Action.UPDATE, "Entity");
  OpenApi.Operation deleteOperation = mockOperation("deleteEntity", Action.DELETE, "Entity");

  @Test
  void testSpecification() {
    final var specification = mock(OpenAPI.class);
    final var provider = mockOpenApiProvider(specification);
    final var harness = new OperationIndexImpl(provider);

    Truth.assertThat(harness.specification()).isSameInstanceAs(specification);
  }

  @Test
  void testGetPath() {
    final var harness = new OperationIndexImpl(
        mockOpenApiProvider(crud)
    );

    Truth.assertThat(harness.getPath(listOperation)).isEqualTo("/entities");
    Truth.assertThat(harness.getPath(createOperation)).isEqualTo("/entities");
    Truth.assertThat(harness.getPath(retrieveOperation)).isEqualTo("/entities/{entityId}");
    Truth.assertThat(harness.getPath(updateOperation)).isEqualTo("/entities/{entityId}");
    Truth.assertThat(harness.getPath(deleteOperation)).isEqualTo("/entities/{entityId}");

  }

  @Test
  void testGetHandlerType() {
    final var harness = new OperationIndexImpl(
        mockOpenApiProvider(crud)
    );

    Truth.assertThat(harness.getHandlerType(listOperation)).isEqualTo(HandlerType.GET);
    Truth.assertThat(harness.getHandlerType(createOperation)).isEqualTo(HandlerType.POST);
    Truth.assertThat(harness.getHandlerType(retrieveOperation)).isEqualTo(HandlerType.GET);
    Truth.assertThat(harness.getHandlerType(updateOperation)).isEqualTo(HandlerType.PUT);
    Truth.assertThat(harness.getHandlerType(deleteOperation)).isEqualTo(HandlerType.DELETE);

  }

  @Test
  void testGetOperation() {
    final var harness = new OperationIndexImpl(
        mockOpenApiProvider(crud)
    );

    Truth.assertThat(harness.getOperation(listOperation).getOperationId()).isEqualTo("listEntity");
    Truth.assertThat(harness.getOperation(createOperation).getOperationId()).isEqualTo("createEntity");
    Truth.assertThat(harness.getOperation(retrieveOperation).getOperationId()).isEqualTo("retrieveEntity");
    Truth.assertThat(harness.getOperation(updateOperation).getOperationId()).isEqualTo("updateEntity");
    Truth.assertThat(harness.getOperation(deleteOperation).getOperationId()).isEqualTo("deleteEntity");

  }

  @Test
  void testOperations() {
    final var harness = new OperationIndexImpl(
        mockOpenApiProvider(crud)
    );

    final var names = harness.operations()
        .map(po -> po.operation().getOperationId())
        .collect(Collectors.toSet());

    Truth.assertThat(names).containsExactly(
        "listEntity", "createEntity", "retrieveEntity", "updateEntity", "deleteEntity"
    );

    final var paths = harness.operations()
        .map(PathOperation::path)
        .collect(Collectors.toSet());

    Truth.assertThat(paths).containsExactly(
        "/entities", "/entities/{entityId}"
    );

    final var methods = harness.operations()
        .map(PathOperation::method)
        .collect(Collectors.toSet());

    Truth.assertThat(methods).containsExactly(
        HandlerType.POST, HandlerType.GET, HandlerType.PUT, HandlerType.DELETE
    );

  }

  @Test
  void testGetPathOperations() {
    final var harness = new OperationIndexImpl(
        mockOpenApiProvider(crud)
    );

    Truth.assertThat(harness.getPathOperation(listOperation).method()).isEqualTo(HandlerType.GET);
    Truth.assertThat(harness.getPathOperation(createOperation).method()).isEqualTo(HandlerType.POST);
    Truth.assertThat(harness.getPathOperation(retrieveOperation).method()).isEqualTo(HandlerType.GET);
    Truth.assertThat(harness.getPathOperation(updateOperation).method()).isEqualTo(HandlerType.PUT);
    Truth.assertThat(harness.getPathOperation(deleteOperation).method()).isEqualTo(HandlerType.DELETE);

  }

}
