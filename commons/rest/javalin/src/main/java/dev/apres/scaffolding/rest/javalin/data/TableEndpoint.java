package dev.apres.scaffolding.rest.javalin.data;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.InvalidItemException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TableDbConnectorFactory;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.TableListResponse;
import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.model.validation.ValidationError;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rest.RestError;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._Metadata;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;

@SuppressWarnings({ "PMD.ExcessiveImports", "PMD.GodClass", "PMD.TooManyFields" })
public class TableEndpoint {

  private static final String DB_ERROR = "db_error";

  @Nonnull
  private final String db;

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Timers by operation (count and duration)
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  private Timer listTimer;
  private Timer queryTimer;
  private Timer createTimer;
  private Timer retrieveTimer;
  private Timer updateTimer;
  private Timer deleteTimer;
  private Timer upsertTimer;

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Failures by operation
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  private Counter listFailures;
  private Counter queryFailures;
  private Counter createFailures;
  private Counter retrieveFailures;
  private Counter updateFailures;
  private Counter deleteFailures;
  private Counter upsertFailures;

  private TableDbConnector connector;

  protected TableEndpoint(@Nonnull final String db) {
    this.db = db;
  }

  /**
   * Lists items in the supplied table.
   */
  public <T> void list(
      @Nonnull final Context context,
      @Nonnull final Class<T> outputClass,
      @Nonnull final TableKey collection,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {

    try {
      final Supplier<TableListResponse<T>> daoOp = () -> connector.list(outputClass, collection, limit, offset);
      final var response = this.listTimer.wrap(daoOp).get();

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .metadata(
                  _Metadata.builder()
                      .total(response.count())
                      .build()
              )
              .data(response.data().collect(Collectors.toList()))
              .build()
      );
    } catch (final AccessForbiddenException e) {
      this.listFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final DbException e) {
      this.listFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error retrieving data from the database"), e);
    }
  }

  /**
   * Queries items in the supplied table.
   */
  public <T> void query(
      @Nonnull final Context context,
      @Nonnull final Class<T> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull ConditionalExpression filter,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {

    try {
      final Supplier<TableListResponse<T>> daoOp = () -> connector.query(outputClass, collection, filter, limit, offset);
      final var response = this.queryTimer.wrap(daoOp).get();

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .metadata(
                  _Metadata.builder()
                      .total(response.count())
                      .build()
              )
              .data(response.data().collect(Collectors.toList()))
              .build()
      );
    } catch (final AccessForbiddenException e) {
      this.queryFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final DbException e) {
      this.queryFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error retrieving data from the database"), e);
    }
  }

  /**
   * Creates an item in the supplied table.
   *
   * <p>Returns an HTTP "201 Created" with the standard success API response containing the current server state of the newly created item.</p>
   *
   * @param context The HTTP execution context.
   * @param outputClass The type of output entity that is being created.
   * @param collection The key for the collection that the model should be created in.
   * @param inputClass The type of input entity that is being created.
   * @param input The input data for the model.
   * @param <InputT> The data type of the input item (representing all writable properties).
   * @param <OutputT> The full data type of the item representing the current server state.
   */
  public <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> void create(
      @Nonnull final Context context,
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT input,
      @Nonnull final Function<InputT, IdentifierT> idProvider
  ) {
    try {
      final Supplier<OutputT> daoOp = () -> connector.create(outputClass, collection, inputClass, input, idProvider);
      final var output = this.createTimer.wrap(daoOp).get();

      context.status(HttpStatus.CREATED);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final InvalidItemException e) {
      this.createFailures.increment();
      throw new RestException(RestStatus.BAD_REQUEST, badRequest(), asRestErrors(e.validationErrors()), e);
    } catch (final AccessForbiddenException e) {
      this.createFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final ItemAlreadyExistsException e) {
      this.createFailures.increment();
      throw new RestException(RestStatus.CONFLICT, conflict(), e);
    } catch (final DbException e) {
      this.createFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error creating data in the database"), e);
    }
  }

  /**
   * Retrieves a given item from the supplied table.
   *
   * @param context The HTTP execution context.
   * @param entityClass The type of entity that is being created.
   * @param identifier The identifier for the item in the collection that should be retrieved.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   */
  public <I, T extends Identifiable<I>> void retrieve(
      @Nonnull final Context context,
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {

    try {
      final Supplier<T> daoOp = () -> connector.retrieve(entityClass, identifier, collection);
      final var output = this.retrieveTimer.wrap(daoOp).get();

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final AccessForbiddenException e) {
      this.retrieveFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final ItemNotFoundException e) {
      this.retrieveFailures.increment();
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
      this.retrieveFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error retrieving data from the database"), e);
    }

  }

  /**
   * Updates an item in the supplied table.
   *
   * <p>Returns an HTTP "200 OK" with the standard success API response containing the current server state of the newly created item.</p>
   *
   * @param context The HTTP execution context.
   * @param outputClass The type of output entity that is being updated.
   * @param identifier The unique identifier of the item within the given collection.
   * @param collection The key for the collection that the model should be updated in.
   * @param inputClass The type of input entity that is being updated.
   * @param input The input data for the model.
   * @param <InputT> The data type of the input item (representing all writable properties).
   * @param <OutputT> The full data type of the item representing the current server state.
   */
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Updateable & Identifiable<IdT>> void update(
      @Nonnull final Context context,
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT input
  ) {

    try {
      final Supplier<OutputT> daoOp = () -> connector.update(outputClass, identifier, collection, inputClass, input);

      final var output = this.updateTimer.wrap(daoOp).get();

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final InvalidItemException e) {
      this.updateFailures.increment();
      throw new RestException(RestStatus.BAD_REQUEST, badRequest(), asRestErrors(e.validationErrors()), e);
    } catch (final AccessForbiddenException e) {
      this.updateFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final ItemNotFoundException e) {
      this.updateFailures.increment();
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
      this.updateFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error updating data in the database"), e);
    }

  }

  /**
   * Deletes an item in the supplied table.
   *
   * <p>Returns an HTTP "204 No Content" with the standard success API response containing the current server state of the newly created item.</p>
   *
   * @param context The HTTP execution context.
   * @param outputClass The type of output entity that is being deleted.
   * @param identifier The unique identifier of the item within the given collection.
   * @param collection The key for the collection that the model should be deleted.
   */
  public <I, T extends Deleteable & Identifiable<I>> void delete(
      @Nonnull final Context context,
      @Nonnull final Class<T> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {
    try {
      final Runnable daoOp = () -> connector.delete(outputClass, identifier, collection);
      this.deleteTimer.wrap(daoOp).run();

      context.status(HttpStatus.NO_CONTENT);

    } catch (final AccessForbiddenException e) {
      this.deleteFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final ItemNotFoundException e) {
      this.deleteFailures.increment();
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
      this.deleteFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error deleting data from the database"), e);
    }

  }

  /**
   * Upserts an item in the supplied table.
   *
   * <p>Returns an HTTP "200 OK" with the standard success API response containing the current server state of the newly created item.</p>
   *
   * @param context The HTTP execution context.
   * @param outputClass The type of output entity that is being upserted.
   * @param identifier The unique identifier of the item within the given collection.
   * @param collection The key for the collection that the model should be upserted in.
   * @param inputClass The type of input entity that is being upserted.
   * @param input The input data for the model.
   * @param <InputT> The data type of the input item (representing all writable properties).
   * @param <OutputT> The full data type of the item representing the current server state.
   */
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Createable & Updateable & Identifiable<IdT>> void upsert(
      @Nonnull final Context context,
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT input
  ) {

    try {
      final Supplier<OutputT> daoOp = () -> connector.upsert(outputClass, identifier, collection, inputClass, input);
      final var output = this.upsertTimer.wrap(daoOp).get();

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final InvalidItemException e) {
      this.upsertFailures.increment();
      throw new RestException(RestStatus.BAD_REQUEST, badRequest(), asRestErrors(e.validationErrors()), e);
    } catch (final AccessForbiddenException e) {
      this.upsertFailures.increment();
      throw new RestException(RestStatus.FORBIDDEN, forbidden(), e);
    } catch (final ItemNotFoundException e) {
      this.upsertFailures.increment();
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
      this.upsertFailures.increment();
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error updating data in the database"), e);
    }

  }

  /**
   * Exposes the connector for sub-classes.
   */
  protected TableDbConnector connector() {
    return connector;
  }

  /**
   * Configures all injectable configuration dependencies.
   *
   * @param factory the table connector factory.
   * @param config the application configuration.
   */
  @Inject
  /* default */ void configure(
      @Nonnull final TableDbConnectorFactory factory,
      @Nonnull final AppConfig config,
      @Nonnull final MonitoringManager monitoringManager
  ) {
    connector = factory.connector(config.get(db));
    this.configureMetrics(monitoringManager);
  }

  private void configureMetrics(@Nonnull final MonitoringManager monitoringManager) {
    this.listTimer = operationTimer(monitoringManager, db, "list");
    this.queryTimer = operationTimer(monitoringManager, db, "query");
    this.createTimer = operationTimer(monitoringManager, db, "create");
    this.retrieveTimer = operationTimer(monitoringManager, db, "retrieve");
    this.updateTimer = operationTimer(monitoringManager, db, "update");
    this.deleteTimer = operationTimer(monitoringManager, db, "delete");
    this.upsertTimer = operationTimer(monitoringManager, db, "upsert");

    this.listFailures = operationFailures(monitoringManager, db, "list");
    this.queryFailures = operationFailures(monitoringManager, db, "query");
    this.createFailures = operationFailures(monitoringManager, db, "create");
    this.retrieveFailures = operationFailures(monitoringManager, db, "retrieve");
    this.updateFailures = operationFailures(monitoringManager, db, "update");
    this.deleteFailures = operationFailures(monitoringManager, db, "delete");
    this.upsertFailures = operationFailures(monitoringManager, db, "upsert");
  }

  private Message badRequest() {
    return SimpleMessage.of("invalid request body");
  }

  private UserMessage conflict() {
    return UserMessage.of("conflict", "could not complete request, an item with the same id already exists");
  }

  private UserMessage forbidden() {
    return UserMessage.of("forbidden", "could not complete request, insufficient privileges");
  }

  private UserMessage notFound(@Nonnull final String identifier) {
    return UserMessage.of("not_found", "no item exists with id {}", identifier);
  }

  private static List<RestError> asRestErrors(@Nonnull final List<ValidationError> validationErrors) {
    return validationErrors.stream()
        .map(validationError -> (RestError) _RestError.builder().path(validationError.path()).message(validationError.message()).build())
        .toList();
  }

  private static Timer operationTimer(
      @Nonnull final MonitoringManager monitoringManager,
      @Nonnull final String db,
      @Nonnull final String operation
  ) {
    return monitoringManager.registry()
        .timer(
            "resource.requests",
            "db", db,
            "operation", operation
        );
  }

  private static Counter operationFailures(
      @Nonnull final MonitoringManager monitoringManager,
      @Nonnull final String db,
      @Nonnull final String operation
  ) {
    return monitoringManager.registry()
        .counter(
            "resource.request.failures",
            "db", db,
            "operation", operation
        );
  }

}
