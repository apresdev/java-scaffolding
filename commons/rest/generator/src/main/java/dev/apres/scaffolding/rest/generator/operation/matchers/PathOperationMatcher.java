package dev.apres.scaffolding.rest.generator.operation.matchers;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

public interface PathOperationMatcher {

  boolean predicate(PathOperation op);

  @Nonnull
  Action actionResolver(PathOperation op);

  @Nonnull
  String entityResolver(PathOperation op);

}
