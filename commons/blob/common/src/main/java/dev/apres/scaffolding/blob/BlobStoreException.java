package dev.apres.scaffolding.blob;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

public class BlobStoreException extends ParameterizedRuntimeException {

  public BlobStoreException(@Nonnull final Message message) {
    super(message);
  }

  public BlobStoreException(@Nonnull final Message message, @Nullable final Throwable cause) {
    super(message, cause);
  }

  public BlobStoreException(@Nonnull final String message) {
    super(message);
  }

  public BlobStoreException(@Nonnull final String message, @Nullable final Throwable cause) {
    super(message, cause);
  }

}
