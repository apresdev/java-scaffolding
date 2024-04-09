package dev.apres.commons.config.common;

import java.beans.Transient;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;

import com.google.common.collect.Maps;

import dev.apres.commons.config.Config;
import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.model.annotation.Model.PropertyType;
import dev.apres.commons.model.annotation.Model.PropertyUsage;

/**
 * Configuration wrapper around the system properties.
 */
@Model
public interface SystemConfig extends Config {

  @Nonnull
  @Property(usage = PropertyUsage.ANY, description = "Properties to register as system properties on startup")
  Map<String, Object> user();

  @Nonnull
  @Property(type = PropertyType.COMPUTED, description = "All system properties, including the user-defined ones through configuration")
  @Transient
  default Map<String, Object> properties() {
    Map<String, Object> properties = Maps.newHashMap();
    for (Entry<Object, Object> property : System.getProperties().entrySet()) {
      properties.put(String.valueOf(property.getKey()), property.getValue());
    }
    properties.putAll(user());
    return Map.copyOf(properties);
  }

}
