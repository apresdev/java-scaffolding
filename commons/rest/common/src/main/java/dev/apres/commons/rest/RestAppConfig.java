package dev.apres.commons.rest;

import javax.annotation.Nonnull;

import dev.apres.commons.config.AppConfig;

public interface RestAppConfig extends AppConfig {

  @Nonnull
  default RestConfig rest() {
    return _RestConfig.builder().build();
  }

}
