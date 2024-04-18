package dev.apres.scaffolding.rest.javalin.error;

import java.util.List;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.rest.javalin.RestException;

@Singleton
/* default */ class RestExceptionHandler extends BaseExceptionHandler<RestException> {

  @Inject
  /* default */ RestExceptionHandler() {
    super();
  }

  @Override
  protected HttpStatus status(@Nonnull RestException exception) {
    return exception.status();
  }

  @Override
  protected List<ApiError> errors(RestException exception) {
    return exception.errors();
  }

}
