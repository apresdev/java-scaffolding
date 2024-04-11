package dev.apres.scaffolding.exception;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;

/**
 * Parameterized runtime exception that can be thrown for branches of code that are not expected to be invoked. This can for instance be used as
 * the default branch of a {@code switch} statement.
 */
public class UnsupportedBranchException extends ParameterizedRuntimeException {

  public UnsupportedBranchException(@Nonnull Message message) {
    super(message);
  }

  public UnsupportedBranchException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public UnsupportedBranchException(@Nonnull String message) {
    super(message);
  }

  public UnsupportedBranchException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
