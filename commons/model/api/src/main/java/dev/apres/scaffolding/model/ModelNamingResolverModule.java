package dev.apres.scaffolding.model;

import dagger.Binds;
import dagger.Module;

@Module
public interface ModelNamingResolverModule {

  @Binds
  ModelNamingResolver bindDefaultModelNamingResolver(DefaultModelNamingResolver resolver);

}
