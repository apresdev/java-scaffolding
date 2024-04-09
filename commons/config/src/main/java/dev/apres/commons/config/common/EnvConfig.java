package dev.apres.scaffolding.config.common;

import java.util.Map;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.model.annotation.Model.PropertyUsage;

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
