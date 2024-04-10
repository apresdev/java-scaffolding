package dev.apres.scaffolding.model;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

@Module
public interface ImmutableModelModule {

  @Binds
  @IntoSet
  ModelNamingResolver bindImmutableModelNamingResolver(ImmutableModelNamingResolver resolver);

}
