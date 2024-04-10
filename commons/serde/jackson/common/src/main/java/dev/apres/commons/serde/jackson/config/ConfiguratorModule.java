package dev.apres.scaffolding.serde.jackson.config;

import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.model.ModelNamingResolver;

public interface ConfiguratorModule {

  /**
   * Dagger module to configure Jackson with all default {@link JacksonConfigurator}.
   */
  @Module(
      includes = {
          DateConfiguratorModule.class,
          EnumConfiguratorModule.class,
          ModuleConfiguratorModule.class,
          NonEmptyConfiguratorModule.class,
          ModelResolverModule.class
      }
  )
  interface DefaultConfiguratorModule {}

  /**
   * Dagger module to configure Jackson with the default date and time formatter and time zone.
   */
  @Module
  interface DateConfiguratorModule {

    @Binds
    @IntoSet
    JacksonConfigurator bindConfigurator(DateConfigurator configurator);

    @Binds
    @IntoSet
    com.fasterxml.jackson.databind.Module bindZonedDateTimeModule(ZonedDateTimeModule module);

  }

  /**
   * Dagger module to configure Jackson to ignore case for enum deserialization.
   */
  @Module
  interface EnumConfiguratorModule {

    @Binds
    @IntoSet
    JacksonConfigurator bindConfigurator(EnumConfigurator configurator);

  }

  /**
   * Dagger module to register all Jackson modules (@link com.fasterxml.jackson.databind.Module) wired by dependency injection.
   */
  @Module
  interface ModuleConfiguratorModule {

    @Binds
    @IntoSet
    JacksonConfigurator bindConfigurator(ModuleConfigurator configurator);

  }

  /**
   * Dagger module to configure Jackson to ignore null and empty values by default.
   *
   * <p>The behaviour can be overridden via {@link dev.apres.scaffolding.serde.SerializationContext#withIncludeNulls(boolean)}.
   */
  @Module
  interface NonEmptyConfiguratorModule {

    @Binds
    @IntoSet
    JacksonConfigurator bindConfigurator(NonEmptyConfigurator configurator);

  }

  /**
   * Dagger module to register the Jackson {@link ModelObjectModule} resolving model object types based on the available {@link ModelNamingResolver}.
   */
  @Module
  interface ModelResolverModule {

    @Binds
    @IntoSet
    com.fasterxml.jackson.databind.Module bindModelResolverModule(ModelObjectModule module);

    @Multibinds
    Set<ModelNamingResolver> bindModelNamingResolvers();

  }

}
