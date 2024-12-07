package dev.apres.scaffolding.rest.generator.operation.matchers;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

public class AnyOfOperationMatcher implements PathOperationMatcher {

  @VisibleForTesting
  @Nonnull
  final List<PathOperationMatcher> delegates;

  public AnyOfOperationMatcher(@Nonnull final List<PathOperationMatcher> delegates) {
    this.delegates = ImmutableList.copyOf(delegates);
  }

  @Override
  public boolean predicate(final PathOperation op) {
    return this.findFirst(op).isPresent();
  }

  @Nonnull
  @Override
  public Action actionResolver(final PathOperation op) {
    return this.findFirst(op)
        .map(delegate -> delegate.actionResolver(op))
        .orElseThrow(() -> new IllegalStateException(
            Messages.format(
                "could not find suitable action resolver for operation {}",
                op.operation().getOperationId()
            )
        ));
  }

  @Nonnull
  @Override
  public String entityResolver(final PathOperation op) {
    return this.findFirst(op)
        .map(delegate -> delegate.entityResolver(op))
        .orElseThrow(() -> new IllegalStateException(
            Messages.format(
                "could not find suitable entity resolver for operation {}",
                op.operation().getOperationId()
            )
        ));
  }

  @Nonnull
  private Optional<PathOperationMatcher> findFirst(final PathOperation op) {
    return this.delegates.stream()
        .filter(delegate -> delegate.predicate(op))
        .findFirst();
  }

}
