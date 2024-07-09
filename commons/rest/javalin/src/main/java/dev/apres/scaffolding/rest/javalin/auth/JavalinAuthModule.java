package dev.apres.scaffolding.rest.javalin.auth;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.rest.javalin.OrderedHandler;

@Module
public interface JavalinAuthModule {

  @Provides
  @Singleton
  @IntoSet
  static OrderedHandler provideAuthEndpoint(AuthHandler handler) {
    return new OrderedHandler(new Endpoint(HandlerType.BEFORE_MATCHED, "/*", handler::handle), OrderedHandler.AUTH_ORDER);
  }

}
