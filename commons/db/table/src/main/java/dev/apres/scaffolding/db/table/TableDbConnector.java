package dev.apres.scaffolding.db.table;

import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Dependency;
import dev.apres.scaffolding.lifecycle.Terminable;
import dev.apres.scaffolding.property.PropertyBasedObject;

public interface TableDbConnector extends Terminable, Dependency {

  /**
   * Creates a new model instance.
   *
   * @param outputClass The type of output entity that is being created.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @param inputClass The type of input entity that is being created.
   * @param item The input data for the model.
   * @param idProvider The identifier provider function
   * @return the newly created model.
   */
  <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> OutputT create(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item,
      @Nonnull Function<InputT, IdentifierT> idProvider
  );

  /**
   * Retrieves an existing model instance.
   *
   * @param entityClass The type of entity that is being created.
   * @param identifier The identifier for the item in the collection that should be retrieved.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @return the newly created model.
   */
  <I, T extends Identifiable<I>> T retrieve(
      @Nonnull Class<T> entityClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection
  );

  /**
   * Updates an existing model instance.
   *
   * @param outputClass The type of output entity that is being updated.
   * @param identifier The identifier for the item in the collection that should be updated.
   * @param collection The key for the collection that the model should be updated in (this should be the partition key)
   * @param inputClass The type of input entity that is being updated.
   * @param item The input data for the model.
   * @return the newly created model.
   */
  <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Updateable & Identifiable<IdT>> OutputT update(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  );

  /**
   * Deletes an existing model instance.
   *
   * @param entityClass The type of entity that is being deleted.
   * @param identifier The identifier for the item in the collection that should be updated (this should be the sort key).
   * @param collection The key for the collection that the model should be deleted in (this should be the partition key)
   */
  <I, T extends Deleteable & Identifiable<I>> void delete(
      @Nonnull Class<T> entityClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection
  );

  /**
   * Upserts a model instance. Creates the instance if it does not existing, otherwise it updates the instance.
   *
   * @param outputClass The output type of entity that is being upserted.
   * @param identifier The identifier for the item in the collection that should be updated (this should be the sort key).
   * @param collection The key for the collection that the model should be updated in (this should be the partition key)
   * @param inputClass The input type of entity that is being upserted.
   * @param item The input data for the model.
   * @return the newly created model.
   */
  <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Createable & Updateable & Identifiable<IdT>> OutputT upsert(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  );

  /**
   * Returns a stream of models that belong to the provided collection.
   *
   * @param entityClass The type of entity that is being listed.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @param limit The maximum number of items to return in the list.
   * @param offset The maximum number of items to return in the list.
   * @return the stream of models for the given collection key.
   */
  <T> TableListResponse<T> list(
      @Nonnull Class<T> entityClass,
      @Nonnull TableKey collection,
      @Nullable Integer limit,
      @Nullable Integer offset
  );

  /**
   * Returns a stream of models that match the query expression in the provided collection.
   *
   * @param entityClass The type of entity that is being listed.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @param filter The filter to apply
   * @param limit The maximum number of items to return in the list.
   * @param offset The maximum number of items to return in the list.
   * @return the stream of models for the given collection key.
   */
  <T> TableListResponse<T> query(
      @Nonnull Class<T> entityClass,
      @Nonnull TableKey collection,
      @Nonnull ConditionalExpression filter,
      @Nullable Integer limit,
      @Nullable Integer offset
  );

  @SuppressWarnings("unchecked")
  static <InputT, IdentifierT> IdentifierT defaultIdentifier(final InputT input) {
    if (input instanceof final Identifiable<?> identifiable) {
      return (IdentifierT) identifiable.id();
    }
    return (IdentifierT) UUID.randomUUID().toString();
  }

}
