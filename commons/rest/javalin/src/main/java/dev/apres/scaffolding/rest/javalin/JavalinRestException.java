package dev.apres.scaffolding.rest.javalin;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.RestError;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._RestError;

public class JavalinRestException extends RestException {

  public JavalinRestException(@Nonnull UserMessage message, @Nullable Throwable cause) {
    this(
        HttpStatus.INTERNAL_SERVER_ERROR,
        message,
        _RestError.builder()
            .message(message.code())
            .description(message.message())
            .build(),
        cause
    );
  }

  public JavalinRestException(@Nonnull HttpStatus status, @Nonnull Message message, RestError error) {
    this(status, message, error, null);
  }

  public JavalinRestException(@Nonnull HttpStatus status, @Nonnull Message message, List<RestError> errors) {
    this(status, message, errors, null);
  }

  public JavalinRestException(@Nonnull HttpStatus status, @Nonnull Message message, RestError error, @Nullable Throwable cause) {
    this(status, message, List.of(error), cause);
  }

  public JavalinRestException(@Nonnull HttpStatus status, @Nonnull Message message, List<RestError> errors, @Nullable Throwable cause) {
    super(new RestStatus(status.getCode(), status.getMessage()), message, errors, cause);
  }

}
