package dev.apres.scaffolding.rest.generator.test.models;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.rest.generator.schema.resolver.ResolverModule;

@Module(
    includes = {
        ResolverModule.class
    }
)
public interface ModelGeneratorModule {

  @Binds
  @Singleton
  ModelGenerator bindModelGeneratorGenerator(ModelGeneratorGenerator generator);

}
