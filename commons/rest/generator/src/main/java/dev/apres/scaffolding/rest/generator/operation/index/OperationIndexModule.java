package dev.apres.scaffolding.rest.generator.operation.index;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;

@SuppressWarnings("ClassEscapesDefinedScope")
@Module
public interface OperationIndexModule {

  @Binds
  @Singleton
  OperationIndex provideOperationIndexImpl(OperationIndexImpl operationIndexImpl);

}
