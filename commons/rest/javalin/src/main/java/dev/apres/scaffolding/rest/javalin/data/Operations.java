package dev.apres.scaffolding.rest.javalin.data;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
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
  default Map<String, String> resolvedVariables(@Nonnull Resolver configResolver) {
    final var resolver = resolver(variables(), configResolver);
    return Loop.map(variables(), v -> String.valueOf(resolver.resolve(v, Resolver.PRESERVE)));
  }

  @Nonnull
  default Map<String, QueryOperation> resolvedOperations(@Nonnull Resolver configResolver) {
    return resolve(operations(), configResolver);
  }

  @Nonnull
  default Map<String, QueryOperation> resolvedReports(@Nonnull Resolver configResolver) {
    return resolve(reports(), configResolver);
  }

  private Resolver resolver(Map<String, String> resolvedVariables, Resolver configResolver) {
    return new PatternReplacementResolver(
        ParameterHandler.VARIABLE_PATTERN,
        key -> resolve(key, resolvedVariables, configResolver)
    );
  }

  private Map<String, QueryOperation> resolve(Map<String, ? extends QueryOperation> queries, Resolver configResolver) {
    return Loop.map(queries, query -> resolve(resolver(resolvedVariables(configResolver), configResolver), query));
  }

  private String resolve(String key, Map<String, String> resolvedVariables, Resolver configResolver) {
    final var property = new dev.apres.scaffolding.property.Property(key);
    if (ParameterHandler.CONFIG_KEY.equals(property.topLevelName())) {
      return String.valueOf(configResolver.resolve(Messages.format("${{}}", property.child().name())));
    }
    return resolvedVariables.get(key);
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
