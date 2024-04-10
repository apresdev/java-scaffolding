package dev.apres.scaffolding.serde.jackson.polymorphism;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

import dev.apres.scaffolding.serde.polymorphism.PolymorphicBinding;
import dev.apres.scaffolding.serde.polymorphism.PolymorphicModule;

/**
 * Dagger module to register the Jackson {@link PolymorphicTypeResolverModule} to dynamically resolve polymorphic types based on the
 * {@link PolymorphicBinding} registered.
 */
@Module(includes = PolymorphicModule.class)
public interface JacksonPolymorphicModule {

  @Binds
  @IntoSet
  com.fasterxml.jackson.databind.Module bindPolymorphicModule(PolymorphicTypeResolverModule module);

}
