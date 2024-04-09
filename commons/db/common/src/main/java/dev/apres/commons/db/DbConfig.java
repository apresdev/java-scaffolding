package dev.apres.commons.db;

import javax.annotation.Nonnull;

import dev.apres.commons.config.common.InheritedConfig;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.serde.jackson.polymorphism.JacksonTypeInfo;

/**
 * Marker interface to denote a database configuration.
 *
 * <p>It extends {@link InheritedConfig} so that a single configuration object can be used to connect to multiple targets with different hosts,
 * urls, ... while still sharing some common configuration.
 */
@JacksonTypeInfo
public interface DbConfig extends InheritedConfig<DbConfig> {

  @Nonnull
  @Property(description = "The name of the database this config points to")
  String name();

}
