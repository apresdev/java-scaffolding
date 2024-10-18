package dev.apres.scaffolding.db;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;

public class AccessForbiddenException extends DbException {

  public AccessForbiddenException(@Nonnull final Message message) {
    super(message);
  }

  public AccessForbiddenException(@Nonnull final Message message, @Nullable final Throwable cause) {
    super(message, cause);
  }

  public AccessForbiddenException(@Nonnull final String message) {
    super(message);
  }

  public AccessForbiddenException(@Nonnull final String message, @Nullable final Throwable cause) {
    super(message, cause);
  }

}
