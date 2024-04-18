package dev.apres.scaffolding.rest.javalin;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.javalin.error.ApiError;
import dev.apres.scaffolding.rest.javalin.error._ApiError;

public class RestException extends ParameterizedRuntimeException {

  private final HttpStatus status;

  private final List<ApiError> errors;

  public RestException(@Nonnull UserMessage message, @Nullable Throwable cause) {
    this(
        HttpStatus.INTERNAL_SERVER_ERROR,
        message,
        _ApiError.builder()
            .message(message.code())
            .description(message.message())
            .build(),
        cause
    );
  }

  public RestException(@Nonnull HttpStatus status, @Nonnull Message message, ApiError error) {
    this(status, message, error, null);
  }

  public RestException(@Nonnull HttpStatus status, @Nonnull Message message, List<ApiError> errors) {
    this(status, message, errors, null);
  }

  public RestException(@Nonnull HttpStatus status, @Nonnull Message message, ApiError error, @Nullable Throwable cause) {
    this(status, message, List.of(error), cause);
  }

  public RestException(@Nonnull HttpStatus status, @Nonnull Message message, List<ApiError> errors, @Nullable Throwable cause) {
    super(message, cause);
    this.status = status;
    this.errors = List.copyOf(errors);
  }

  public HttpStatus status() {
    return status;
  }

  public List<ApiError> errors() {
    return errors;
  }

}
