package dev.apres.scaffolding.rest.auth.jwt;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.RestAppConfig;

public interface RestJwtAppConfig extends RestAppConfig {

  @Nonnull
  @Override
  default RestJwtConfig rest() {
    return _RestJwtConfig.builder().build();
  }

}
