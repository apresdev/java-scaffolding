package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.re2j.Pattern;
import io.javalin.http.Context;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlDbConnectorFactory;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlQuery.SqlParameter;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.resolver.PatternReplacementResolver;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.rest.javalin.data.DataResponse.ApiStatus;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;
import dev.apres.scaffolding.type.ArrayType;
import dev.apres.scaffolding.util.Check;

public abstract class QueryEndpoint {

  private static final String MISSING_PARAMETER = "missing_parameter";

  private static final String SQL_PARAMETER = "?";
  private static final Pattern SQL_PARAMETER_PATTERN = PatternReplacementResolver.buildPattern('$', '{', '}', ':');

  public enum Type {
    GET, LIST
  }

  private Map<String, QueryOperation> operations;
  private SqlDbConnector connector;

  protected abstract InputStreamSupplier queries();

  protected <T> void execute(
      Context context,
      String operationId,
      Type type,
      Iterable<EndpointParameter> parameters,
      SqlRecordBuilder<T> recordBuilder
  ) {
    QueryOperation operation = operations.get(operationId);

    Map<String, Object> sqlParameters = parameters(context, parameters);
    SqlQuery source = sqlSource(operation, sqlParameters);

    Object response;
    if (type == Type.LIST) {
      response = list(operation, source, recordBuilder);
    } else {
      response = get(operation, source, recordBuilder);
    }

    context.json(response);
  }

  @Inject
    /* default */ void configure(@Nonnull @Yaml Serde serde, @Nonnull SqlDbConnectorFactory factory, @Nonnull AppConfig config) {
    Operations spec = serde.deserialize(new StreamSerializedInput(queries()), Operations.class);
    operations = spec.operations();
    connector = factory.connector(config.get(spec.db()));
  }

  private Map<String, Object> parameters(Context context, Iterable<EndpointParameter> parameters) {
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

  private Object parameterValue(Context context, EndpointParameter parameter) {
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

  private SqlQuery sqlSource(QueryOperation operation, Map<String, Object> parameters) {
    String source = operation.source();

    List<SqlParameter<?>> queryParameters = Lists.newArrayList();
    Resolver resolver = new PatternReplacementResolver(SQL_PARAMETER_PATTERN, param -> resolve(queryParameters, parameters.get(param)));
    source = (String) resolver.resolve(source);

    return new SqlQuery(source, queryParameters);
  }

  private String resolve(List<SqlParameter<?>> queryParameters, Object value) {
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

  private _DataResponse<?> list(QueryOperation operation, SqlQuery source, SqlRecordBuilder<?> recordBuilder) {
    List<?> data = connector.list(addColumns(source, operation), recordBuilder);
    long total = connector.count(new SqlQuery(
        Messages.format("""
                        SELECT count(*)
                        {}
                        """, source.sql()
        ),
        source.parameters()
    ));
    return _DataResponse.builder()
        .status(ApiStatus.success)
        .metadata(_Metadata.builder()
                      .total(total)
                      .build())
        .data(data)
        .build();
  }

  private Object get(QueryOperation operation, SqlQuery source, SqlRecordBuilder<?> recordBuilder) {
    return _DataResponse.builder()
        .status(ApiStatus.success)
        .data(connector.get(addColumns(source, operation), recordBuilder))
        .build();
  }

  private SqlQuery addColumns(SqlQuery source, QueryOperation operation) {
    return new SqlQuery(
        Messages.format("""
                        SELECT
                          {}
                        {}
                        """, operation.columns(), source.sql()),
        source.parameters()
    );
  }

}
