package io.lavyzon.commons.config.common;

import java.util.Map;
import javax.annotation.Nonnull;

import io.lavyzon.commons.config.Config;
import io.lavyzon.commons.model.annotation.Model;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyType;
import io.lavyzon.commons.model.annotation.Model.PropertyUsage;

/**
 * Configuration wrapper around the environment variables.
 */
@Model
public interface EnvConfig extends Config {

  @Nonnull
  @Property(type = PropertyType.LAZY, usage = PropertyUsage.ANY, description = "Environment variables")
  default Map<String, String> variables() {
    return System.getenv();
  }

}
