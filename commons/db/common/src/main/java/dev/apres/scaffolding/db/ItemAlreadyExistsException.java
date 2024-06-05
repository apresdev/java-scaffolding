package dev.apres.scaffolding.db;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;

public class ItemAlreadyExistsException extends DbException {

  public ItemAlreadyExistsException(@Nonnull Message message) {
    super(message);
  }

  public ItemAlreadyExistsException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public ItemAlreadyExistsException(@Nonnull String message) {
    super(message);
  }

  public ItemAlreadyExistsException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
