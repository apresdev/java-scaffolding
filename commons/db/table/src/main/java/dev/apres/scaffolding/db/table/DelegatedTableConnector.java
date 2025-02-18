package dev.apres.scaffolding.db.table;

import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.patterns.delegate.Delegated;
import dev.apres.scaffolding.property.PropertyBasedObject;

public abstract class DelegatedTableConnector extends Delegated<TableDbConnector> implements TableDbConnector {

  public DelegatedTableConnector(@Nonnull final TableDbConnector delegate) {
    super(delegate);
  }

  // Note - the delegate connector registers with the Terminator via the delegated register call.  As such, this connector does not need to delegate
  // the terminate call.
  @SuppressWarnings("PMD.EmptyMethodInAbstractClassShouldBeAbstract")
  @Override
  public void terminate() {
    // Do nothing.
  }

  @Override
  public void register(@Nonnull final Terminator terminator) {
    this.delegate.register(terminator);
  }

  @Override
  public <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> OutputT create(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider
  ) {
    return this.delegate.create(outputClass, collection, inputClass, item, idProvider);
  }

  @Override
  public <I, T extends Identifiable<I>> T retrieve(
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {

    return this.delegate.retrieve(entityClass, identifier, collection);
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Updateable & Identifiable<IdT>> OutputT update(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    return this.delegate.update(outputClass, identifier, collection, inputClass, item);
  }

  @Override
  public <I, T extends Deleteable & Identifiable<I>> void delete(
      @Nonnull final Class<T> entityClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection
  ) {
    this.delegate.delete(entityClass, identifier, collection);
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Createable & Updateable & Identifiable<IdT>> OutputT upsert(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    return this.delegate.upsert(outputClass, identifier, collection, inputClass, item);
  }

  @Override
  public <T> TableListResponse<T> list(
      @Nonnull final Class<T> entityClass,
      @Nonnull final TableKey collection,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {
    return this.delegate.list(entityClass, collection, limit, offset);
  }

  @Override
  public <T> TableListResponse<T> query(
      @Nonnull final Class<T> entityClass,
      @Nonnull final TableKey collection,
      @Nonnull final ConditionalExpression filter,
      @Nullable final Integer limit,
      @Nullable final Integer offset
  ) {
    return this.delegate.query(entityClass, collection, filter, limit, offset);
  }

  @Override
  public Status check() {
    return this.delegate.check();
  }

}
