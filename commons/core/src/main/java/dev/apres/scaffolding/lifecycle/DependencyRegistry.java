package dev.apres.scaffolding.lifecycle;

import java.util.Set;
import javax.annotation.Nonnull;

public interface DependencyRegistry {

  void register(@Nonnull Dependency dependency);

  Set<Dependency> dependencies();

}
