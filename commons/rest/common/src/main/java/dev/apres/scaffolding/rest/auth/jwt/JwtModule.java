package dev.apres.scaffolding.rest.auth.jwt;

import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.rest.auth.AuthenticationHandler;

@Module(includes = _JwtAuthConfig_Module.class)
public interface JwtModule {

  @Binds
  AuthenticationHandler bindJwtAuthenticationHandler(JwtAuthenticationHandler handler);

  @Multibinds
  Set<JwtProcessor> bindJwtProcessors();

}
