package dev.apres.scaffolding.blob;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.config.common.InheritedConfig;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonTypeInfo;

/**
 * Marker interface to denote a Blob Store configuration.
 *
 * <p>It extends {@link InheritedConfig} so that a single configuration object can be used to connect to multiple targets with different hosts,
 * urls, ... while still sharing some common configuration.
 */
@JacksonTypeInfo
public interface BlobStoreConfig extends InheritedConfig<BlobStoreConfig> {

  @Nonnull
  @Property(description = "The name of the object store this config points to")
  String name();

}
