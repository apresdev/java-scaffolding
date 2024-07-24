package dev.apres.scaffolding.rest.generator;

import java.util.Set;
import javax.inject.Singleton;

import dagger.Component;

import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.FullyResolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.source.table.OpenApiAnnotationProcessor;
import dev.apres.scaffolding.rest.generator.source.table.TableSourceModule;
import dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestGenerator;
import dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestModule;
import dev.apres.scaffolding.rest.generator.test.models.ModelGeneratorModule;

@Singleton
@Component(
    modules = {
        OpenApiModule.class,
        ModelGeneratorModule.class,
        IntegrationTestModule.class,
        TableSourceModule.class
    }
)
public interface GeneratorComponent {

  @FullyResolved
  OpenApiProvider fullyResolvedApi();

  @Unresolved
  OpenApiProvider unresolvedApi();

  OperationIndex operationIndex();

  Resolver resolver();

  IntegrationTestGenerator integrationTests();

  Set<OpenApiAnnotationProcessor> generators();

}
