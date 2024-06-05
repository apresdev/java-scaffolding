package dev.apres.scaffolding.db.table;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.lifecycle.Terminable;

public interface TableDbConnector extends Terminable {

  /**
   * Creates a new model instance.
   *
   * @param outputClass The type of output entity that is being created.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @param inputClass The type of input entity that is being created.
   * @param item The input data for the model.
   * @return the newly created model.
   */
  <InputT, OutputT extends InputT> OutputT create(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  );

  /**
   * Creates a new model instance.
   *
   * @param entityClass The type of entity that is being created.
   * @param identifier The identifier for the item in the collection that should be retrieved.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @return the newly created model.
   */
  <T extends MutableEntity> T retrieve(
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
  <InputT, OutputT extends InputT> OutputT update(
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
  <T extends MutableEntity> void delete(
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
  <InputT, OutputT extends InputT> OutputT upsert(
      @Nonnull Class<OutputT> outputClass,
      @Nonnull String identifier,
      @Nonnull TableKey collection,
      @Nonnull Class<InputT> inputClass,
      @Nonnull InputT item
  );

  /**
   * Returns a stream of models that .
   *
   * @param entityClass The type of entity that is being listed.
   * @param collection The key for the collection that the model should be created in (this should be the partition key)
   * @param limit The maximum number of items to return in the list.
   * @param offset The maximum number of items to return in the list.
   * @return the stream of models for the given collection key.
   */
  <T extends MutableEntity> TableListResponse<T> list(
      @Nonnull Class<T> entityClass,
      @Nonnull TableKey collection,
      @Nullable Integer limit,
      @Nullable Integer offset
  );

}
