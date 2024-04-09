package dev.apres.commons.config.common;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.commons.config.Config;
import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.model.annotation.Model.PropertyType;
import dev.apres.commons.model.annotation.Model.PropertyUsage;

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
