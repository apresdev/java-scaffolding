package dev.apres.scaffolding.rest.javalin.auth;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;

@Module
public interface JavalinAuthModule {

  @Provides
  @Singleton
  @IntoSet
  static Endpoint provideAuthEndpoint(AuthHandler handler) {
    return new Endpoint(HandlerType.BEFORE_MATCHED, "/*", handler::handle);
  }

}
