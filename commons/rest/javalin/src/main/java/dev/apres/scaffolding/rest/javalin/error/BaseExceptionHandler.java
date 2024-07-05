package dev.apres.scaffolding.rest.javalin.error;

import java.util.List;
import javax.annotation.Nonnull;
import javax.inject.Inject;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.http.HttpStatus;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;

import dev.apres.scaffolding.exception.ParameterizedException;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.RestError;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.tracing.TracingManager;

/* default */ abstract class BaseExceptionHandler<E extends Exception> extends LogAwareSingleton implements ExceptionHandler<E> {

  private static final String DEFAULT_CODE = "rest_error";
  private static final String DEFAULT_MESSAGE = "Unknown server error";

  /* default */ static final String EX_HANDLED = "ex_handled";

  private Tracer tracer;

  protected abstract HttpStatus status(@Nonnull E exception);

  @Override
  public void handle(@Nonnull E exception, @Nonnull Context ctx) {
    Span span = tracer.currentSpan();
    if (span != null) {
      span.error(exception);
    }
    log().error("Error executing endpoint: {}", ctx.path(), exception);
    ctx.status(status(exception))
        .json(_RestResponse.builder()
                  .status(ApiStatus.failure)
                  .data(errors(exception))
                  .build());
    ctx.attribute(EX_HANDLED, true);
  }

  protected List<RestError> errors(E exception) {
    return List.of(error(exception));
  }

  protected RestError error(Exception exception) {
    String code = DEFAULT_CODE;
    String error = DEFAULT_MESSAGE;
    if (exception instanceof ParameterizedException parameterizedException) {
      Message message = parameterizedException.message();
      if (message instanceof UserMessage userMessage) {
        error = message.message();
        code = userMessage.code();
      }
    }
    return _RestError.builder()
        .message(code)
        .description(error)
        .build();
  }

  @Inject
  /* default */ void configure(TracingManager tracingManager) {
    this.tracer = tracingManager.tracer();
  }

}
