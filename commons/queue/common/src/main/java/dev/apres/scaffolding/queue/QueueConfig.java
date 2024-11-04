package dev.apres.scaffolding.queue;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.common.InheritedConfig;
import dev.apres.scaffolding.config.common.ToggleConfig;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

/**
 * Marker interface to denote a queue configuration.
 *
 * <p>It extends {@link InheritedConfig} so that a single configuration object can be used to connect to multiple targets with different hosts,
 * urls, ... while still sharing some common configuration.
 */
@JacksonTypeInfo
public interface QueueConfig extends InheritedConfig<QueueConfig>, ToggleConfig {

  @Nonnull
  @Property(description = "The name of the queue this config points to")
  String name();

  @Nonnull
  @Override
  default State state() {
    return State.ON;
  }

}
