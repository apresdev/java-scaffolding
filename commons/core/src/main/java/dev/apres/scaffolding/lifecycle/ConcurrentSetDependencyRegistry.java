package dev.apres.scaffolding.lifecycle;

import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.Sets;

@Singleton
/* default */ class ConcurrentSetDependencyRegistry implements DependencyRegistry {

  private final Set<Dependency> dependencies = Sets.newConcurrentHashSet();

  @Inject
  /* default */ ConcurrentSetDependencyRegistry() {
    super();
  }

  @Override
  public void register(@Nonnull Dependency dependency) {
    dependencies.add(dependency);
  }

  @Override
  public Set<Dependency> dependencies() {
    return Set.copyOf(dependencies);
  }

}
