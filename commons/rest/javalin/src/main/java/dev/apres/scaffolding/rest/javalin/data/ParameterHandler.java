package dev.apres.scaffolding.rest.javalin.data;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.re2j.Pattern;
import io.javalin.http.Context;

import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.property.PropertyResolver;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.util.Check;

/* default */ final class ParameterHandler {

  private static final String MISSING_PARAMETER = "missing_parameter";
  private static final String SQL_PARAMETER = "?";
  private static final Pattern SQL_PARAMETER_PATTERN = PatternReplacementResolver.buildPattern('?', '{', '}', ':');
  private static final String CONTEXT_KEY = "ctx";

  private ParameterHandler() {
    throw new AssertionError();
  }

  /* default */ static Map<String, Object> parameters(Context context, Iterable<EndpointParameter> parameters) {
    Map<String, Object> parameterValues = Maps.newHashMap();
    for (EndpointParameter parameter : parameters) {
      Object value = parameterValue(context, parameter);
      Check.that(value != null || !parameter.required())
          .otherwise(() -> UserMessage.of(
              MISSING_PARAMETER,
              "Missing required parameter '{}' in {}",
              parameter.name(), parameter.type()
          ));
      parameterValues.put(parameter.name(), parameter.value().cast(value));
    }
    return parameterValues;
  }

  /* default */ static SqlQuery sqlSource(QueryOperation operation, Map<String, Object> parameters) {
    String source = operation.source();

    List<SqlParameter<?>> queryParameters = Lists.newArrayList();
    Resolver resolver = new PatternReplacementResolver(SQL_PARAMETER_PATTERN, param -> resolve(queryParameters, resolve(parameters, param)));
    source = (String) resolver.resolve(source);

    return new SqlQuery(source, queryParameters);
  }

  private static Object resolve(Map<String, Object> parameters, String key) {
    Object value = parameters.get(key);
    if (value == null) {
      Property property = new Property(key);
      value = PropertyResolver.INSTANCE.get(Map.of(CONTEXT_KEY, dev.apres.scaffolding.context.Context.get()), property);
    }
    return value;
  }

  private static Object parameterValue(Context context, EndpointParameter parameter) {
    String name = parameter.name();
    boolean array = parameter.value() instanceof ArrayType;
    return switch (parameter.type()) {
      case PATH -> context.pathParam(name);
      case QUERY -> array ? context.queryParams(name) : context.queryParam(name);
      case HEADER -> context.header(name);
      case COOKIE -> context.cookie(name);
      default -> null;
    };
  }

  private static String resolve(Collection<? super SqlParameter<?>> queryParameters, Object value) {
    if (value instanceof Iterable<?> iterable) {
      StringBuilder sb = new StringBuilder();
      boolean notFirst = false;
      for (Object element : iterable) {
        queryParameters.add(SqlParameter.object(element));
        if (notFirst) {
          sb.append(", ");
        }
        sb.append(SQL_PARAMETER);
        notFirst = true;
      }
      return sb.toString();
    }
    queryParameters.add(SqlParameter.object(value));
    return SQL_PARAMETER;
  }

}
