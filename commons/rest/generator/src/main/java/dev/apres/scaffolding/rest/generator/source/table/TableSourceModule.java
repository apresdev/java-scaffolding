package dev.apres.scaffolding.rest.generator.source.table;

import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndexModule;
import dev.apres.scaffolding.rest.generator.test.cases.IntegrationTestModule;
import dev.apres.scaffolding.rest.generator.test.models.ModelGeneratorModule;

@SuppressWarnings("ClassEscapesDefinedScope")
@Module(
    includes = {
        OpenApiModule.class,
        ModelGeneratorModule.class,
        OperationIndexModule.class,
        IntegrationTestModule.class
    }
)
public interface TableSourceModule {

  @Binds
  ModelGenerator bindTableModelGenerator(TableModelGenerator generator);

  @Binds
  SourceGenerator bindTableOperationsGenerator(TableOperationsGenerator generator);

  @Multibinds
  Set<OperationGenerator> bindOperationGenerators();

  @Binds
  @IntoSet
  OperationGenerator bindListOperationGenerator(ListOperationGenerator generator);

  @Binds
  @IntoSet
  OperationGenerator bindCreateOperationGenerator(CreateOperationGenerator generator);

  @Binds
  @IntoSet
  OperationGenerator bindRetrieveOperationGenerator(RetrieveOperationGenerator generator);

  @Binds
  @IntoSet
  OperationGenerator bindUpdateOperationGenerator(UpdateOperationGenerator generator);

  @Binds
  @IntoSet
  OperationGenerator bindDeleteOperationGenerator(DeleteOperationGenerator generator);

  @Binds
  @IntoSet
  OperationGenerator bindUpsertOperationGenerator(UpsertOperationGenerator generator);

  @Binds
  @IntoSet
  OpenApiAnnotationProcessor bindTableSourceGenerator(TableSourceProcessor generator);

}
