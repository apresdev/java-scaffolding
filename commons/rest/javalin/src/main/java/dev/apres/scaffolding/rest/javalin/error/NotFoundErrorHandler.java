package dev.apres.scaffolding.rest.javalin.error;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;

@Singleton
/* default */ class NotFoundErrorHandler implements Handler {

  private static final String NOT_FOUND = "not_found";

  @Inject
  /* default */ NotFoundErrorHandler() {
    super();
  }

  @Override
  public void handle(@Nonnull Context ctx) throws Exception {
    if (ctx.attribute(BaseExceptionHandler.EX_HANDLED) == null) {
      Message message = SimpleMessage.of("{} {} not found", ctx.method(), ctx.path());
      throw new JavalinRestException(HttpStatus.NOT_FOUND, message, _RestError.builder()
          .message(NOT_FOUND)
          .description(message.message())
          .build());
    }
  }

}
