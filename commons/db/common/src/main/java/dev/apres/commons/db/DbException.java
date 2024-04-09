package dev.apres.scaffolding.db;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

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
