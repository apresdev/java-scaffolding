package io.lavyzon.commons.config;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.exception.ParameterizedRuntimeException;
import io.lavyzon.commons.message.Message;

public class ConfigurationException extends ParameterizedRuntimeException {

  public ConfigurationException(@Nonnull Message message) {
    super(message);
  }

  public ConfigurationException(@Nonnull Message message, @Nullable Throwable cause) {
    super(message, cause);
  }

  public ConfigurationException(@Nonnull String message) {
    super(message);
  }

  public ConfigurationException(@Nonnull String message, @Nullable Throwable cause) {
    super(message, cause);
  }

}
