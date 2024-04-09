package dev.apres.scaffolding.serde.polymorphism;

import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.model.ModelNamingResolver;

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
