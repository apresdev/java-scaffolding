package dev.apres.scaffolding.rest.generator.test.cases;

import java.util.Set;
import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndexModule;
import dev.apres.scaffolding.rest.generator.schema.resolver.ResolverModule;
import dev.apres.scaffolding.rest.generator.test.models.ModelGeneratorModule;

@SuppressWarnings("ClassEscapesDefinedScope")
@Module(
    includes = {
        OpenApiModule.class,
        ModelGeneratorModule.class,
        ResolverModule.class,
        OperationIndexModule.class
    }
)
public interface IntegrationTestModule {

  @Multibinds
  Set<TestGenerator> multiBindTestGenerator();

  @Binds
  IntegrationTestGenerator bindIntegrationTests(IntegrationTestGeneratorImpl integrationTests);

  @Binds
  @Singleton
  @IntoSet
  TestGenerator bindListTestGenerator(ListTestGenerator generator);

  @Binds
  @Singleton
  @IntoSet
  TestGenerator bindCreateTestGenerator(CreateTestGenerator generator);

  @Binds
  @Singleton
  @IntoSet
  TestGenerator bindRetrieveTestGenerator(RetrieveTestGenerator generator);

  @Binds
  @Singleton
  @IntoSet
  TestGenerator bindUpdateTestGenerator(UpdateTestGenerator generator);

  @Binds
  @Singleton
  @IntoSet
  TestGenerator bindDeleteTestGenerator(DeleteTestGenerator generator);

  @Binds
  @Singleton
  @IntoSet
  TestGenerator bindUpsertTestGenerator(UpsertTestGenerator generator);

}
