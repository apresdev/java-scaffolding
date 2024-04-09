package io.lavyzon.commons.rest;

import javax.annotation.Nonnull;

import io.lavyzon.commons.config.AppConfig;

public interface RestAppConfig extends AppConfig {

  @Nonnull
  default RestConfig rest() {
    return _RestConfig.builder().build();
  }

}
