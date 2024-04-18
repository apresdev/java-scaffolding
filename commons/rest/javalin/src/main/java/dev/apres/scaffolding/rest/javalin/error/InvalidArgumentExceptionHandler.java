package dev.apres.scaffolding.rest.javalin.error;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.exception.InvalidArgumentException;

@Singleton
/* default */ class InvalidArgumentExceptionHandler extends BaseExceptionHandler<InvalidArgumentException> {

  @Inject
  /* default */ InvalidArgumentExceptionHandler() {
    super();
  }

  @Override
  protected HttpStatus status(@Nonnull InvalidArgumentException exception) {
    return HttpStatus.BAD_REQUEST;
  }

}
