package dev.apres.scaffolding.rest.javalin.data;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.util.Loop;

@Model
public interface Operations {

  @Nonnull
  @Property(description = "The name of the property with the DB configuration to use")
  String db();

  @Nonnull
  @Property(alias = "vars")
  Map<String, String> variables();

  @Nonnull
  @Property(description = "The query to execute for each endpoint operation")
  Map<String, QueryOperation> operations();

  @Nonnull
  @Property(description = "The query to execute for each generic report")
  Map<String, QueryOperation> reports();

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  default Map<String, QueryOperation> resolvedOperations() {
    return resolve(operations());
  }

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  default Map<String, QueryOperation> resolvedReports() {
    return resolve(reports());
  }

  private Map<String, QueryOperation> resolve(Map<String, ? extends QueryOperation> queries) {
    Resolver resolver = new PatternReplacementResolver(ParameterHandler.VARIABLE_PATTERN, key -> variables().get(key));
    return Loop.map(queries, query -> resolve(resolver, query));
  }

  private QueryOperation resolve(Resolver resolver, QueryOperation operation) {
    return _QueryOperation
        .builder()
        .from(operation)
        .projections(resolve(resolver, operation.projections()))
        .count(resolve(resolver, operation.count()))
        .query(resolve(resolver, operation.query()))
        .paging(resolve(resolver, operation.paging()))
        .build();
  }

  private String resolve(Resolver resolver, String value) {
    if (value == null) {
      return null;
    }
    return (String) resolver.resolve(value, Resolver.PRESERVE);
  }

}
