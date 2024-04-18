package dev.apres.scaffolding.rest.javalin.error;

import java.util.List;
import javax.annotation.Nonnull;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.exception.ParameterizedException;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.javalin.ApiResponse.ApiStatus;
import dev.apres.scaffolding.rest.javalin._ApiResponse;

/* default */ abstract class BaseExceptionHandler<E extends Exception> extends LogAwareSingleton implements ExceptionHandler<E> {

  private static final String DEFAULT_CODE = "rest_error";

  /* default */ static final String EX_HANDLED = "ex_handled";

  protected abstract HttpStatus status(@Nonnull E exception);

  @Override
  public void handle(@Nonnull E exception, @Nonnull Context ctx) {
    log().error("Error executing endpoint: {}", ctx.path(), exception);
    ctx.status(status(exception))
        .json(_ApiResponse.builder()
                  .status(ApiStatus.failure)
                  .data(errors(exception))
                  .build());
    ctx.attribute(EX_HANDLED, true);
  }

  protected List<ApiError> errors(E exception) {
    return List.of(error(exception));
  }

  protected ApiError error(Exception exception) {
    String code = DEFAULT_CODE;
    String error;
    if (exception instanceof ParameterizedException parameterizedException) {
      Message message = parameterizedException.message();
      error = message.message();
      if (message instanceof UserMessage userMessage) {
        code = userMessage.code();
      }
    } else {
      error = exception.getMessage();
    }
    return _ApiError.builder()
        .message(code)
        .description(error)
        .build();
  }

}
