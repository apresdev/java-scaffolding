package dev.apres.scaffolding.rest.generator.operation.matchers;

import javax.annotation.Nonnull;

import com.google.re2j.Pattern;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;

public class CreateOperationResolver extends BaseActionOperationMatcher {

  protected CreateOperationResolver(@Nonnull final Resolver resolver, @Nonnull final Table table) {
    super(resolver, HandlerType.POST, HttpStatus.CREATED, Action.CREATE, Pattern.compile(table.operations().createPattern()));
  }

  @Override
  public boolean predicate(final PathOperation op) {
    if (!super.predicate(op)) {
      return false;
    }

    final var responseEntity = this.responseEntity(op);
    if (null == responseEntity) {
      return false;
    }

    final var requestEntity = this.requestEntity(op);
    if (null == requestEntity) {
      return false;
    }

    return (responseEntity + "Input").equalsIgnoreCase(requestEntity);
  }

}
