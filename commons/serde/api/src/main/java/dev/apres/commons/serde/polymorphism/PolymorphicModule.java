package io.lavyzon.commons.serde.polymorphism;

import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

import io.lavyzon.commons.model.ModelNamingResolver;

/**
 * Module binding the {@link PolymorphicResolver} to a registry based on {@link PolymorphicBinding} available in the dependency graph.
 */
@Module
public interface PolymorphicModule {

  @Binds
  PolymorphicResolver bindPolymorphicBindingRegistry(PolymorphicBindingRegistry registry);

  @Multibinds
  Set<PolymorphicBinding> bindPolymorphicBindings();

  @Multibinds
  Set<ModelNamingResolver> bindModelNameResolvers();

}
