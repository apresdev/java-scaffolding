package dev.apres.scaffolding.db.table;

import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.annotations.VisibleForTesting;

import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.util.Check;

public abstract class DelegatedTableConnector implements TableDbConnector {

  @VisibleForTesting
  @Nonnull
  protected final TableDbConnector delegate;

  public DelegatedTableConnector(@Nonnull final TableDbConnector delegate) {
    Check.notNull(delegate, "delegate");
    this.delegate = delegate;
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

}
