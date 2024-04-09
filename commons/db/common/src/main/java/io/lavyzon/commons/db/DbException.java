package io.lavyzon.commons.db;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.exception.ParameterizedRuntimeException;
import io.lavyzon.commons.message.Message;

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
