package dev.apres.scaffolding.rest.generator.schema.resolver;

import dagger.Binds;
import dagger.Module;

@SuppressWarnings("ClassEscapesDefinedScope")
@Module
public interface ResolverModule {

  @Binds
  Resolver bindShallowResolver(ShallowResolver resolver);

}
