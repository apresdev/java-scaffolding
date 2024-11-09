package dev.apres.scaffolding.db.table;

import java.util.function.Function;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.InvalidItemException;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.model.validation.ValidationProvider;
import dev.apres.scaffolding.property.PropertyBasedObject;

/**
 * A ValidatingTableConnector is a delegating table connector that guards all mutation operations to ensure that input models are valid BEFORE they
 * are written to the underlying table connector.
 */
/* default */ class ValidatingTableConnector extends DelegatedTableConnector {

  /**
   * The validation provider, used to lookup custom validators for input models.
   */
  @Nonnull
  private final ValidationProvider validationProvider;

  /**
   * Creates an instance of a ValidatingTableConnector.
   *
   * @param delegate The table connector where actual db operations are delegated to.
   * @param validationProvider The validation provider, used to lookup custom validators for input models.
   */
  /* default */ ValidatingTableConnector(
      @Nonnull final TableDbConnector delegate,
      @Nonnull final ValidationProvider validationProvider
  ) {
    super(delegate);
    this.validationProvider = validationProvider;
  }

  @Override
  public <InputT extends PropertyBasedObject<InputT>, IdentifierT, OutputT extends Createable> OutputT create(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item,
      @Nonnull final Function<InputT, IdentifierT> idProvider
  ) {
    validateInput(inputClass, item);
    return super.create(outputClass, collection, inputClass, item, idProvider);
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Updateable & Identifiable<IdT>> OutputT update(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    validateInput(inputClass, item);
    return super.update(outputClass, identifier, collection, inputClass, item);
  }

  @Override
  public <IdT, InputT extends PropertyBasedObject<InputT>, OutputT extends Createable & Updateable & Identifiable<IdT>> OutputT upsert(
      @Nonnull final Class<OutputT> outputClass,
      @Nonnull final String identifier,
      @Nonnull final TableKey collection,
      @Nonnull final Class<InputT> inputClass,
      @Nonnull final InputT item
  ) {
    validateInput(inputClass, item);
    return super.upsert(outputClass, identifier, collection, inputClass, item);
  }

  /**
   * Validates the input model.
   *
   * <p>Looks up the validator from the {@link ValidationProvider} then validates the input.
   *
   * @param inputClass The class of the input model.
   * @param input The input model.
   * @param <T> The input model type.
   * @throws InvalidItemException if a validation error occurred.
   */
  private <T> void validateInput(@Nonnull final Class<T> inputClass, @Nonnull final T input) {

    // Lookup the appropriate validator, then validate the input.
    final var validationResult = this.validationProvider.provide(inputClass).validate(input);

    // Ensure that the validation succeeded.
    if (!validationResult.status()) {
      throw new InvalidItemException(
          inputClass,
          validationResult.errors()
      );
    }
  }

}
