package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import io.javalin.http.Context;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlDbConnectorFactory;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.RestResponse;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest._Metadata;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;

public abstract class QueryEndpoint extends LogAwareSingleton {

  private static final String DB_ERROR = "db_error";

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

    Map<String, Object> sqlParameters = ParameterHandler.parameters(context, parameters);
    SqlQuery source = ParameterHandler.sqlSource(operation, sqlParameters);

    try {
      Object response;
      if (type == Type.LIST) {
        response = list(operation, source, recordBuilder);
      } else {
        response = get(operation, source, recordBuilder);
      }

      context.json(response);

    } catch (DbException e) {
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error fetching data from the database"), e);
    }
  }

  @Inject
  /* default */ void configure(@Nonnull @Yaml Serde serde, @Nonnull SqlDbConnectorFactory factory, @Nonnull AppConfig config) {
    Operations spec = serde.deserialize(new StreamSerializedInput(queries()), Operations.class);
    operations = spec.resolvedOperations();
    connector = factory.connector(config.get(spec.db()));
  }

  private RestResponse<?> list(QueryOperation operation, SqlQuery source, SqlRecordBuilder<?> recordBuilder) {
    List<?> data = connector.list(addProjections(source, operation), recordBuilder);
    long total = connector.count(new SqlQuery(
        Messages.format("""
                        SELECT count(*)
                        {}
                        """, source.sql()
        ),
        source.parameters()
    ));
    return _RestResponse.builder()
        .status(ApiStatus.success)
        .metadata(_Metadata.builder()
                      .total(total)
                      .build())
        .data(data)
        .build();
  }

  private RestResponse<?> get(QueryOperation operation, SqlQuery source, SqlRecordBuilder<?> recordBuilder) {
    return _RestResponse.builder()
        .status(ApiStatus.success)
        .data(connector.get(addProjections(source, operation), recordBuilder))
        .build();
  }

  private SqlQuery addProjections(SqlQuery source, QueryOperation operation) {
    return new SqlQuery(
        Messages.format("""
                        SELECT
                          {}
                        {}
                        """, operation.projections(), source.sql()),
        source.parameters()
    );
  }

}
