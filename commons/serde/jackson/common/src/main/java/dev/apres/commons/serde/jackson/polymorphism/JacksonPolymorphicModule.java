package io.lavyzon.commons.serde.jackson.polymorphism;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

import io.lavyzon.commons.serde.polymorphism.PolymorphicBinding;
import io.lavyzon.commons.serde.polymorphism.PolymorphicModule;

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
