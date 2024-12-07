package dev.apres.scaffolding.rest.generator.operation.matchers;

import javax.annotation.Nonnull;
import javax.inject.Singleton;

import dagger.Component;
import io.swagger.v3.oas.models.OpenAPI;

import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndexModule;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.schema.resolver.ResolverModule;
import dev.apres.scaffolding.test.BaseTest;

public class BaseOperationResolverTest extends BaseTest {

  TestComponent component(@Nonnull final OpenAPI specification) {
    final var component = DaggerBaseOperationResolverTest_TestComponent.create();
    component.provider().configure(specification);
    return component;
  }

  @Singleton
  @Component(
      modules = {
          OpenApiModule.class,
          ResolverModule.class,
          OperationIndexModule.class
      }
  )
  interface TestComponent {

    @Unresolved
    OpenApiProvider provider();

    OperationIndex operationIndex();

    Resolver resolver();

  }

}
