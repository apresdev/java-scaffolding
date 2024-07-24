package dev.apres.scaffolding.rest.generator.operation.matchers;

import javax.annotation.Nonnull;

import com.google.re2j.Pattern;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;

abstract class BaseActionOperationMatcher extends BaseOperationMatcher {

  @Nonnull
  protected final Pattern operationIdPattern;
  @Nonnull
  private final Action action;
  @Nonnull
  private final HandlerType expectedMethod;

  public BaseActionOperationMatcher(
      @Nonnull final Resolver resolver,
      @Nonnull final HandlerType expectedMethod,
      @Nonnull final HttpStatus expectedSuccessStatus,
      @Nonnull final Action action,
      @Nonnull final Pattern operationIdPattern
  ) {
    super(resolver, expectedSuccessStatus);
    this.action = action;
    this.expectedMethod = expectedMethod;
    this.operationIdPattern = operationIdPattern;
  }

  @Override
  public boolean predicate(final PathOperation op) {
    return this.expectedMethod.equals(op.method())
           && this.operationIdPattern.matcher(op.operation().getOperationId()).matches();
  }

  @Nonnull
  @Override
  public Action actionResolver(final PathOperation op) {
    return this.action;
  }

}
