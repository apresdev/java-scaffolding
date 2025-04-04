package dev.apres.scaffolding.model;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

@Module(includes = ModelNamingResolverModule.class)
public interface ImmutableModelModule {

  @Binds
  @IntoSet
  ModelNamingResolver bindImmutableModelNamingResolver(ImmutableModelNamingResolver resolver);

}
