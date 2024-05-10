package dev.apres.scaffolding.rest.javalin.data;

import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.db.DbException;
import dev.apres.scaffolding.db.ItemAlreadyExistsException;
import dev.apres.scaffolding.db.ItemNotFoundException;
import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.db.table.TableDbConnectorFactory;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._Metadata;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;

public class TableEndpoint {

  private static final String DB_ERROR = "db_error";

  @Nonnull
  private final String db;

  private TableDbConnector connector;

  protected TableEndpoint(@Nonnull final String db) {
    this.db = db;
  }

  /**
   * Creates an item in the supplied table.
   *
   * <p>Returns an HTTP "201 Created" with the standard success API response containing the current server state of the newly created item.</p>
   *
   * @param context The HTTP execution context.
   * @param outputClass The type of output entity that is being created.
   * @param collection The key for the collection that the model should be created in.
   * @param <T> The full data type of the item representing the current server state.
   */
  public <T> void list(
      @Nonnull final Context context,
      @Nonnull final Class<T> outputClass,
      @Nonnull final TableKey collection,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {

    try {
      final var response = connector.list(outputClass, collection, limit, offset);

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

    } catch (final DbException e) {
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
  public <InputT extends PropertyBasedObject<InputT>, OutputT extends Createable> void create(
      @Nonnull final Context context,
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT input
  ) {

    try {

      final var output = connector.create(outputClass, collection, inputClass, input);

      context.status(HttpStatus.CREATED);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final ItemAlreadyExistsException e) {
      throw new RestException(RestStatus.CONFLICT, conflict(), e);
    } catch (final DbException e) {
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

      final var output = connector.retrieve(entityClass, identifier, collection);

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final ItemNotFoundException e) {
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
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

      final var output = connector.update(outputClass, identifier, collection, inputClass, input);

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final ItemNotFoundException e) {
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);

    } catch (final DbException e) {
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

      connector.delete(outputClass, identifier, collection);

      context.status(HttpStatus.NO_CONTENT);

    } catch (final ItemNotFoundException e) {
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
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

      final var output = connector.upsert(outputClass, identifier, collection, inputClass, input);

      context.status(HttpStatus.OK);

      context.json(
          _RestResponse.builder()
              .status(ApiStatus.success)
              .data(output)
              .build()
      );

    } catch (final ItemNotFoundException e) {
      throw new RestException(RestStatus.NOT_FOUND, notFound(identifier), e);
    } catch (final DbException e) {
      throw new JavalinRestException(UserMessage.of(DB_ERROR, "Error updating data in the database"), e);
    }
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
      @Nonnull final AppConfig config
  ) {
    connector = factory.connector(config.get(db));
  }

  private UserMessage conflict() {
    return UserMessage.of("conflict", "could not complete request, an item with the same id already exists");
  }

  private UserMessage notFound(@Nonnull final String identifier) {
    return UserMessage.of("not_found", "no item exists with id {}", identifier);
  }

}
