package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import io.javalin.http.Context;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.manager.ConfigManagerModule.Config;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.sql.SqlDbConnector;
import dev.apres.scaffolding.db.sql.SqlDbConnectorFactory;
import dev.apres.scaffolding.db.sql.SqlQuery;
import dev.apres.scaffolding.db.sql.SqlRecordBuilder;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.resolver.Resolver;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestResponse;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._Metadata;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;
import dev.apres.scaffolding.rest.javalin.data.ReportMetadata.ColumnMetadata;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Firsts;

public abstract class QueryEndpoint extends LogAwareSingleton {

  private static final String DB_ERROR = "db_error";
  private static final String MISSING_REPORT = "missing_report";
  private static final String PROJECTION_PLACEHOLDER = "__projections";

  public enum Type {
    GET, LIST, REPORT
  }

  private Map<String, QueryOperation> operations;
  private Map<String, QueryOperation> reports;
  private Map<String, List<ColumnMetadata>> reportsMetadata;
  private Map<String, String> variables;
  private SqlDbConnector connector;

  protected abstract InputStreamSupplier queries();

  public void report(Context context, String parameter) {
    String reportId = context.pathParam(parameter);
    QueryOperation operation = reports.get(reportId);
    Check.that(operation != null)
        .otherwiseThrow(() -> new RestException(RestStatus.NOT_FOUND, UserMessage.of(MISSING_REPORT, "Unknown report ID {}", reportId)));

    List<ColumnMetadata> columns = reportsMetadata.get(reportId);
    execute(context, reportId, operation, Type.REPORT, reader -> Reports.sqlRecordBuilder(reader, columns));
  }

  protected <T> void execute(
      Context context,
      String operationId,
      Type type,
      SqlRecordBuilder<T> recordBuilder
  ) {
    QueryOperation operation = operations.get(operationId);
    execute(context, operationId, operation, type, recordBuilder);
  }

  protected <T> void execute(
      Context context,
      String operationId,
      QueryOperation operation,
      Type type,
      SqlRecordBuilder<T> recordBuilder
  ) {
    try {
      Object response = switch (type) {
        case LIST -> list(operation, context, recordBuilder);
        case GET -> get(operation, context, recordBuilder);
        default -> report(operationId, operation, context, recordBuilder);
      };

      context.json(response);

    } catch (DbException e) {
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error fetching data from the database"), e);
    }
  }

  @Inject
    /* default */ void configure(
      @Nonnull @Yaml Serde serde,
      @Nonnull SqlDbConnectorFactory factory,
      @Nonnull AppConfig config,
      @Nonnull @Config Resolver resolver
  ) {
    Operations spec = serde.deserialize(new StreamSerializedInput(queries()), Operations.class);
    connector = factory.connector(config.get(spec.db()));
    operations = spec.resolvedOperations(resolver);
    reports = spec.resolvedReports(resolver);
    if (!reports.isEmpty()) {
      reportsMetadata = Reports.reportsMetadata(getClass(), serde);
    }
    this.variables = spec.resolvedVariables(resolver);
  }

  private RestResponse<?> list(QueryOperation operation, Context context, SqlRecordBuilder<?> recordBuilder) {
    String paging = paging(operation);
    List<?> data = connector.list(addProjections(operation, paging, context), recordBuilder);
    long total = connector.count(count(operation, context));
    return _RestResponse.builder()
        .status(ApiStatus.success)
        .metadata(_Metadata.builder()
                      .total(total)
                      .build())
        .data(data)
        .build();
  }

  private RestResponse<?> get(QueryOperation operation, Context context, SqlRecordBuilder<?> recordBuilder) {
    return _RestResponse.builder()
        .status(ApiStatus.success)
        .data(connector.get(addProjections(operation, "", context), recordBuilder))
        .build();
  }

  private RestResponse<?> report(String id, QueryOperation operation, Context context, SqlRecordBuilder<?> recordBuilder) {
    SqlQuery query = addProjections(operation, paging(operation), context);
    List<?> records = connector.list(query, recordBuilder);
    long total = connector.count(count(operation, context));
    return _RestResponse.builder()
        .status(ApiStatus.success)
        .metadata(_ReportMetadata.builder()
                      .columns(reportsMetadata.get(id))
                      .total(total)
                      .build())
        .data(records)
        .build();
  }

  private SqlQuery addProjections(QueryOperation operation, String paging, Context context) {
    String query = operation.query();
    String projections = operation.projections();
    if (projections != null) {
      query = query.replace(PROJECTION_PLACEHOLDER, projections);
    }
    return ParameterHandler.sqlSource(variables, query + paging, context);
  }

  private String paging(QueryOperation operation) {
    return Firsts.nonNull(operation.paging(), "").get();
  }

  private SqlQuery count(QueryOperation operation, Context context) {
    String count = operation.count();
    if (count == null) {
      return ParameterHandler.sqlSource(variables, "/* count */ " + operation.query().replace(PROJECTION_PLACEHOLDER, "count(*)"), context);
    }
    return ParameterHandler.sqlSource(variables, count, context);
  }

}
