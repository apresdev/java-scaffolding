package dev.apres.scaffolding.config;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.exception.ParameterizedRuntimeException;
import dev.apres.scaffolding.message.Message;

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
