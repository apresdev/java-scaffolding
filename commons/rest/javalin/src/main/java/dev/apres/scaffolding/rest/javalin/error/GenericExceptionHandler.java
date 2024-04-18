package dev.apres.scaffolding.rest.javalin.error;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.HttpStatus;

@Singleton
/* default */ class GenericExceptionHandler extends BaseExceptionHandler<Exception> {

  @Inject
  /* default */ GenericExceptionHandler() {
    super();
  }

  @Override
  protected HttpStatus status(@Nonnull Exception exception) {
    return HttpStatus.INTERNAL_SERVER_ERROR;
  }

}
