package dev.apres.scaffolding.rest.generator.operation.index;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.annotation.Nonnull;

import io.swagger.v3.oas.models.OpenAPI;

import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;

public interface TestOpenApiProvider {

  default OpenApiProvider mockOpenApiProvider(@Nonnull final OpenAPI specification) {
    final var provider = mock(OpenApiProvider.class);
    when(provider.get()).thenReturn(specification);
    return provider;
  }

}
