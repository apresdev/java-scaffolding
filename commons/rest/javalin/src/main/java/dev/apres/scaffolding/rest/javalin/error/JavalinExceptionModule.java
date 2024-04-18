package dev.apres.scaffolding.rest.javalin.error;

import java.util.function.Consumer;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rest.javalin.RestException;

@Module
public interface JavalinExceptionModule {

  @Provides
  @IntoSet
  static Consumer<Javalin> provideExceptionHandler(GenericExceptionHandler handler) {
    return app -> app.exception(Exception.class, handler);
  }

  @Provides
  @IntoSet
  static Consumer<Javalin> provideInvalidArgumentExceptionHandler(InvalidArgumentExceptionHandler handler) {
    return app -> app.exception(InvalidArgumentException.class, handler);
  }

  @Provides
  @IntoSet
  static Consumer<Javalin> provideRestExceptionHandler(RestExceptionHandler handler) {
    return app -> app.exception(RestException.class, handler);
  }

  @Provides
  @IntoSet
  static Consumer<Javalin> provideNotFoundErrorHandler(NotFoundErrorHandler handler) {
    return app -> app.error(HttpStatus.NOT_FOUND, handler);
  }

}
