package dev.apres.scaffolding.rest.generator.operation.matchers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;

public interface TestOpenApiOperationAnnotations {

  default OpenApi.Operation mockOperation(
      @Nonnull final String operationId,
      @Nonnull final Action action,
      @Nonnull final String entity
  ) {
    final OpenApi.Operation operation = mock(OpenApi.Operation.class);

    when(operation.value()).thenReturn(operationId);
    when(operation.action()).thenReturn(action);
    when(operation.entity()).thenReturn(entity);

    return operation;
  }

}
