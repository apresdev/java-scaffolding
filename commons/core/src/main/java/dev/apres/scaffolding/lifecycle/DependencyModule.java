package dev.apres.scaffolding.lifecycle;

import dagger.Binds;
import dagger.Module;

@Module
public interface DependencyModule {

  @Binds
  DependencyRegistry bindDependencyRegistry(ConcurrentSetDependencyRegistry dependencyRegistry);

}
