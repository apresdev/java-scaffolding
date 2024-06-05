package dev.apres.scaffolding.db;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.message.Message;

public class ItemNotFoundException extends DbException {

  public ItemNotFoundException(@Nonnull Message message) {
    super(message);
  }

  public ItemNotFoundException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public ItemNotFoundException(@Nonnull String message) {
    super(message);
  }

  public ItemNotFoundException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
