package dev.apres.commons.config;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.commons.exception.ParameterizedRuntimeException;
import dev.apres.commons.message.Message;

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
