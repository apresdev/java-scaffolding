package dev.apres.scaffolding.rest.auth.jwt;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rest.RestConfig;

@Model
public interface RestJwtConfig extends RestConfig {

  @Nonnull
  @Override
  default JwtAuthConfig auth() {
    return _JwtAuthConfig.builder().build();
  }

}
