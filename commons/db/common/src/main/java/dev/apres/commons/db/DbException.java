package dev.apres.commons.db;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.commons.exception.ParameterizedRuntimeException;
import dev.apres.commons.message.Message;

public class DbException extends ParameterizedRuntimeException {

  public DbException(@Nonnull Message message) {
    super(message);
  }

  public DbException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public DbException(@Nonnull String message) {
    super(message);
  }

  public DbException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
