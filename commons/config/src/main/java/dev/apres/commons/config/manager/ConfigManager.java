package dev.apres.scaffolding.config.manager;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.property.Property;

public interface ConfigManager {

  /**
   * Provides the configuration for this process, loading it the first time it is accessed.
   */
  @Nonnull
  <C extends AppConfig> C config();

  /**
   * Updates the value of the given property.
   *
   * <p>Subscribers to configuration changes where the property is defined will be notified.
   *
   * <p>If the property points to a configuration that is marked as read-only with
   * {@link dev.apres.scaffolding.model.annotation.Model.PropertyUsage#READ_ONLY}, or if it is a computed value
   * ({@link dev.apres.scaffolding.model.annotation.Model.PropertyType#COMPUTED} or
   * {@link dev.apres.scaffolding.model.annotation.Model.PropertyType#LAZY}),
   * this will fail with a {@link dev.apres.scaffolding.config.ConfigurationException} as the value cannot be modified.
   *
   * <p>Note that any property resolution that happened on startup will not be re-applied after the modification of a property. If
   * {@code property2} was resolved base on the value of {@code property1} when the configuration was initially loaded, modifying {@code property1}
   * will not update {@code property2}.
   */
  void update(@Nonnull Property property, @Nullable Object value);

}
