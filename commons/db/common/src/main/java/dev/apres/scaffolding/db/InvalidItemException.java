package dev.apres.scaffolding.db;

import java.util.List;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.validation.ValidationError;
import dev.apres.scaffolding.util.Classes;

public class InvalidItemException extends DbException {

  @Nonnull
  private final List<ValidationError> validationErrors;

  public InvalidItemException(
      @Nonnull final Class<?> itemClass,
      @Nonnull final List<ValidationError> validationErrors
  ) {
    super(
        Messages.format(
            "invalid {}",
            Classes.simpleName(itemClass)
        )
    );

    // Make an immutable copy of the errors.
    this.validationErrors = List.copyOf(validationErrors);
  }

  public List<ValidationError> validationErrors() {
    return this.validationErrors;
  }

}
