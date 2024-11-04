package dev.apres.scaffolding.config.manager;

import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;

import com.google.common.collect.Lists;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.config.common.SystemConfig;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.pubsub.NotifyOnChangedValuePublisher;

/* default */ class ConfigUpdater {

  private final AppConfig config;
  private final Property property;
  private final Object value;

  /* default */ ConfigUpdater(AppConfig config, Property property, Object value) {
    super();
    this.config = config;
    this.property = property;
    this.value = value;
  }

  /* default */ AppConfig update() {
    AppConfig updatedConfig;
    try {
      updatedConfig = (AppConfig) config.with(property, value);
    } catch (UnsupportedBranchException e) {
      throw new ConfigurationException(SimpleMessage.of("Read-only property '{}' cannot be updated", property), e);
    }
    notifySubscribers(config, updatedConfig, property);
    return updatedConfig;
  }

  @SuppressWarnings("deprecation")
  private void notifySubscribers(Config source, Config updated, Property key) {
    if (source == null) {
      // if the source was null, there were no subscribers, nothing to notify
      return;
    }
    NotifyOnChangedValuePublisher<Config, ConfigChangedEvent> publisher = source.publisher().get();
    if (updated != null) {
      // make sure the updated value is working with the same publisher
      // this would already be the case if a value within the config was updated, but it wouldn't be if a brand-new instance of the config was
      // provided
      updated.publisher().set(publisher);
    }
    publisher.update(updated, (previous, current) -> new ConfigChangedEvent(current, updatedProperties(previous, current, key)));

    if (updated instanceof SystemConfig system) {
      updateSystemProperties(system);
    }
  }

  private Iterable<String> updatedProperties(Config source, Config updated, Property key) {
    if (key == null) {
      // the config object itself was modified, check what properties within it were changed
      if (updated == null) {
        // the config was removed, all properties from the source config were changed
        return source.propertyNames();
      }
      // compare source and updated values
      List<String> modified = Lists.newArrayList();
      for (Entry<String, Object> entry : source.entries()) {
        if (!Objects.equals(entry.getValue(), updated.get(entry.getKey()))) {
          modified.add(entry.getKey());
        }
      }
      return modified;
    }

    // check what was the top-level value of the property that was modified
    String topLevelProperty = key.topLevelName();
    Object sourceValue = source.get(topLevelProperty);
    Object updatedValue = updated.get(topLevelProperty);

    if (sourceValue instanceof Config || updatedValue instanceof Config) {
      // if it is a nested config object, notify subscribers as needed
      notifySubscribers((Config) sourceValue, (Config) updatedValue, key.child());
    }

    // if the key is a top-level key, then that's the only thing that was modified
    if (key.isTopLevel()) {
      return List.of(topLevelProperty);
    }
    // otherwise, also include the full name of the property that was modified
    return List.of(topLevelProperty, key.name());
  }

  /* default */ static void updateSystemProperties(SystemConfig systemConfig) {
    for (Entry<String, Object> property : systemConfig.user().entrySet()) {
      System.setProperty(property.getKey(), String.valueOf(property.getValue()));
    }
  }

}
