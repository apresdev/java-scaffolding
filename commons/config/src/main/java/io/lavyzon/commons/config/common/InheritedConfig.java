package io.lavyzon.commons.config.common;

import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.lavyzon.commons.config.Config;
import io.lavyzon.commons.model.annotation.Model.Property;
import io.lavyzon.commons.model.annotation.Model.PropertyUsage;
import io.lavyzon.commons.model.annotation.Model.Transient;

public interface InheritedConfig<C extends InheritedConfig<C>> extends Config {

  @Property(usage = PropertyUsage.ANY)
  @Nonnull
  Map<String, Object> nested();

  @Nonnull
  C withNested(@Nonnull Map<String, ?> nested);

  @Nonnull
  @Property(singular = "child")
  @Transient
  Map<String, C> children();

  @Nonnull
  C withChildren(@Nonnull Map<String, ? extends C> children);

  @Nonnull
  default C child(@Nullable String name) {
    return children().getOrDefault(name, withChildren(Map.of()));
  }

}
