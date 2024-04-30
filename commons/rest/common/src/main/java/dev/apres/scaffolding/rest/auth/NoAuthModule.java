package dev.apres.scaffolding.rest.auth;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;

import dev.apres.scaffolding.rest.auth.NoAuthModule.NoAuthzModule;

@Module(includes = NoAuthzModule.class)
public interface NoAuthModule {

  @Provides
  @Singleton
  static AuthenticationHandler provideNoopAuthenticationHandler() {
    return ctx -> {};
  }

  @Module
  interface NoAuthzModule {

    @Provides
    @Singleton
    static AuthorizationHandler provideNoopAuthorizationHandler() {
      return ctx -> {};
    }

  }

}
