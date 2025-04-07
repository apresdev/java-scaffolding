package dev.apres.scaffolding.rest;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.UserMessage;

public class RestException extends ParameterizedRuntimeException {

  private final RestStatus status;

  private final List<RestError> errors;

  public RestException(@Nonnull UserMessage message, @Nullable Throwable cause) {
    this(RestStatus.INTERNAL_SERVER_ERROR, message, restErrorFromMessage(message), cause);
  }

  public RestException(@Nonnull RestStatus status, @Nonnull UserMessage message) {
    this(status, message, (Throwable) null);
  }

  public RestException(@Nonnull RestStatus status, @Nonnull UserMessage message, @Nullable Throwable cause) {
    this(status, message, restErrorFromMessage(message), cause);
  }

  public RestException(@Nonnull RestStatus status, @Nonnull Message message, RestError error) {
    this(status, message, error, null);
  }

  public RestException(@Nonnull RestStatus status, @Nonnull Message message, List<RestError> errors) {
    this(status, message, errors, null);
  }

  public RestException(@Nonnull RestStatus status, @Nonnull Message message, RestError error, @Nullable Throwable cause) {
    this(status, message, List.of(error), cause);
  }

  public RestException(@Nonnull RestStatus status, @Nonnull Message message, List<RestError> errors, @Nullable Throwable cause) {
    super(message, cause);
    this.status = status;
    this.errors = List.copyOf(errors);
  }

  public RestStatus status() {
    return status;
  }

  public List<RestError> errors() {
    return errors;
  }

  @Override
  public String getMessage() {
    return Messages.format("{}. Errors: {}", super.getMessage(), errors);
  }

  private static RestError restErrorFromMessage(UserMessage message) {
    return _RestError.builder()
        .message(message.code())
        .description(message.message())
        .build();
  }

}
