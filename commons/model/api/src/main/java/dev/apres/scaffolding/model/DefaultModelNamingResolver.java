package dev.apres.scaffolding.model;

import java.util.Optional;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
    /* default */ class DefaultModelNamingResolver implements ModelNamingResolver {

  private final Set<ModelNamingResolver> resolvers;

  @Inject
    /* default */ DefaultModelNamingResolver(@Nonnull Set<ModelNamingResolver> resolvers) {
    super();
    this.resolvers = resolvers;
  }

  @Override
  public boolean canBeModelType(@Nonnull Class<?> type) {
    for (ModelNamingResolver resolver : resolvers) {
      if (resolver.canBeModelType(type)) {
        return true;
      }
    }
    return false;
  }

  @Nonnull
  @Override
  public Optional<Class<?>> modelImplementation(@Nonnull Class<?> baseClass) {
    for (ModelNamingResolver resolver : resolvers) {
      Optional<Class<?>> implementation = resolver.modelImplementation(baseClass);
      if (implementation.isPresent()) {
        return implementation;
      }
    }
    return Optional.empty();
  }

  @Nonnull
  @Override
  public Optional<Class<?>> modelBaseClass(@Nonnull Class<?> implementation) {
    for (ModelNamingResolver resolver : resolvers) {
      Optional<Class<?>> baseClass = resolver.modelBaseClass(implementation);
      if (baseClass.isPresent()) {
        return baseClass;
      }
    }
    return Optional.empty();
  }

}
