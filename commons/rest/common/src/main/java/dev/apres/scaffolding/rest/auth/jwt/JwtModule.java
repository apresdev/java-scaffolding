package dev.apres.scaffolding.rest.auth.jwt;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.rest.auth.AuthenticationHandler;

@Module(includes = _JwtAuthConfig_Module.class)
public interface JwtModule {

  @Binds
  AuthenticationHandler bindJwtAuthenticationHandler(JwtAuthenticationHandler handler);

}
