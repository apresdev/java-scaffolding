package dev.apres.scaffolding.rest.generator.operation.matchers;

import javax.annotation.Nonnull;

import com.google.re2j.Pattern;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;

public class ListOperationResolver extends BaseActionOperationMatcher {

  public static final String ARRAY = "array";

  protected ListOperationResolver(@Nonnull final Resolver resolver, @Nonnull final Table table) {
    super(resolver, HandlerType.GET, HttpStatus.OK, Action.LIST, Pattern.compile(table.operations().listPattern()));
  }

  @Override
  public boolean predicate(final PathOperation op) {
    if (!super.predicate(op)) {
      return false;
    }

    final var schema = this.responseData(op);
    if (null == schema) {
      return false;
    }

    if (!ARRAY.equalsIgnoreCase(schema.getType())) {
      return false;
    }

    final var entityName = entityNameFromRef(schema.getItems());
    return entityName != null;
  }

}
