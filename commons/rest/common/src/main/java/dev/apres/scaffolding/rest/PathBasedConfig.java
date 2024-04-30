package dev.apres.scaffolding.rest;

import javax.annotation.Nonnull;

import com.google.re2j.Pattern;

import dev.apres.scaffolding.config.common.ToggleConfig;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;

@Model
public interface PathBasedConfig extends ToggleConfig {

  @Nonnull
  String path();

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  default Pattern pattern() {
    return Pattern.compile(path());
  }

  default boolean applies(@Nonnull String path) {
    return pattern().matches(path);
  }

}
