package dev.apres.scaffolding.rest;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.AppConfig;

public interface RestAppConfig extends AppConfig {

  @Nonnull
  default RestConfig rest() {
    return _RestConfig.builder().build();
  }

}
