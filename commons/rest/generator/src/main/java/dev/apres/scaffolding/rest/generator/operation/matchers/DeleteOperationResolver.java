package dev.apres.scaffolding.rest.generator.operation.matchers;

import javax.annotation.Nonnull;

import com.google.re2j.Pattern;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.util.Check;

public class DeleteOperationResolver extends BaseActionOperationMatcher {

  protected DeleteOperationResolver(@Nonnull final Resolver resolver, @Nonnull final Table table) {
    super(resolver, HandlerType.DELETE, HttpStatus.NO_CONTENT, Action.DELETE, Pattern.compile(table.operations().deletePattern()));
  }

  @Nonnull
  @Override
  public String entityResolver(final PathOperation op) {
    final var matcher = this.operationIdPattern.matcher(op.operation().getOperationId());
    Check.that(matcher.matches())
        .otherwise(
            () -> SimpleMessage.of("failed to extract entity for DELETE operation {}", op.operation().getOperationId())
        );

    return matcher.group(1);
  }

}
