package dev.apres.scaffolding.rest.javalin.data;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.re2j.Pattern;
import io.javalin.http.Context;

import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.property.PropertyResolver;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;

/* default */ final class ParameterHandler {

  private static final String MISSING_PARAMETER = "missing_parameter";
  private static final String SQL_PARAMETER = "?";
  private static final Pattern SQL_PARAMETER_PATTERN = PatternReplacementResolver.buildPattern('?', '{', '}', ':');
  private static final String REQUEST_KEY = "req";
  private static final String CONTEXT_KEY = "ctx";
  private static final String BODY_ATTRIBUTE = GenericRequestBody.class.getName();
  /* default */ static final Pattern VARIABLE_PATTERN = PatternReplacementResolver.VARIABLE_PATTERN;
  public static final String CONFIG_KEY = "cfg";

  private ParameterHandler() {
    throw new AssertionError();
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  /* default */ static SqlQuery sqlSource(Map<String, String> variables, String query, Context ctx) {
    List<SqlParameter<?>> queryParameters = Lists.newArrayList();
    Map<String, Object> data = ImmutableMap.<String, Object>builder()
        .put(REQUEST_KEY, new RequestWrapper(ctx))
        .put(CONTEXT_KEY, dev.apres.scaffolding.context.Context.get())
        .putAll(variables)
        .build();
    Resolver variableResolver = new PatternReplacementResolver(VARIABLE_PATTERN, key -> String.valueOf(resolve(data, key)));
    Resolver sqlParameterResolver = new PatternReplacementResolver(
        SQL_PARAMETER_PATTERN,
        param -> resolve(queryParameters, resolve(data, param))
    );
    try {
      String resolvedQuery = (String) variableResolver.resolve(query);
      resolvedQuery = (String) sqlParameterResolver.resolve(resolvedQuery);
      return new SqlQuery(resolvedQuery, queryParameters);
    } catch (ParameterizedRuntimeException e) {
      throw new InvalidArgumentException(UserMessage.of(MISSING_PARAMETER, e.getMessage()), e);
    }
  }

  private static Object resolve(Map<String, Object> data, String key) {
    return PropertyResolver.INSTANCE.get(data, new Property(key));
  }

  private static String resolve(Collection<? super SqlParameter<?>> queryParameters, Object value) {
    if (value == null || value instanceof Iterable<?> iterable && Iterables.isEmpty(iterable)) {
      return null;
    }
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

  /* default */ record RequestWrapper(@Nonnull Context ctx) implements PropertyBasedObject<RequestWrapper> {

    private static final String BODY = "body";
    private static final String PATH = "path";
    private static final String QUERY = "query";
    private static final String HEADER = "header";
    private static final String COOKIE = "cookie";

    @Nullable
    @Override
    public <V> V getTopLevel(@Nonnull String name) {
      throw new UnsupportedBranchException(SimpleMessage.of("Unknown request parameter: '{}'"));
    }

    @Nonnull
    @Override
    public <V> RequestWrapper withTopLevel(@Nonnull String name, @Nullable V value) {
      throw new UnsupportedBranchException("'withTopLevel' not implemented");
    }

    @Nonnull
    @Override
    public Set<String> propertyNames() {
      return Set.of(
          BODY,
          PATH,
          QUERY,
          HEADER,
          COOKIE
      );
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <V> V get(@Nonnull Property property) {
      String topLevelName = property.topLevelName();
      return switch (topLevelName) {
        case BODY -> PropertyResolver.INSTANCE.get(body(), property.child());
        case PATH -> (V) ctx.pathParam(property.child().name());
        case QUERY -> (V) queryParam(property.child().name());
        case HEADER -> (V) ctx.header(property.child().name());
        case COOKIE -> (V) ctx.cookie(property.child().name());
        default -> throw new UnsupportedBranchException(SimpleMessage.of("Missing required parameter '{}'", property));
      };
    }

    private Object queryParam(String name) {
      List<String> values = ctx.queryParams(name);
      if (values.isEmpty()) {
        return null;
      }
      return values;
    }

    private Object body() {
      Object body = ctx.attribute(BODY_ATTRIBUTE);
      if (body == null) {
        body = ctx.bodyAsClass(GenericRequestBody.class);
        ctx.attribute(BODY_ATTRIBUTE, body);
      }
      return body;
    }

  }

}
