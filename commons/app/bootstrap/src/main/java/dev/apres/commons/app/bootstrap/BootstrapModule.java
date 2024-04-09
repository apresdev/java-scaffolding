package dev.apres.commons.app.bootstrap;

import java.util.Set;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.Multibinds;

import dev.apres.commons.config.AppConfig;
import dev.apres.commons.config.EmptyAppConfig;
import dev.apres.commons.config.manager.ConfigManager;
import dev.apres.commons.config.manager.ConfigModule;
import dev.apres.commons.date.DatesModule;
import dev.apres.commons.lifecycle.Initializable;
import dev.apres.commons.lifecycle.TerminatorModule;
import dev.apres.commons.monitoring.MonitoringConfig;
import dev.apres.commons.monitoring.MonitoringModule;
import dev.apres.commons.monitoring._MonitoringConfig;
import dev.apres.commons.serde.jackson.DefaultJacksonModule;
import dev.apres.commons.serde.jackson.converter.JacksonConverterModule;
import dev.apres.commons.serde.jackson.yaml.YamlModule;

/**
 * Dagger module with the minimal dependencies required to bootstrap an application with {@link Bootstrap}.
 */
@Module(
    includes = {
        DatesModule.class,
        DefaultJacksonModule.class,
        JacksonConverterModule.class,
        YamlModule.class,
        ConfigModule.class,
        MonitoringModule.class,
        TerminatorModule.class,
        SystemShutdownModule.class
    }
)
public interface BootstrapModule {

  @Multibinds
  Set<Initializable> bootstrapables();

  @Provides
  @Singleton
  static AppConfig provideAppConfig(ConfigManager configManager) {
    return configManager.config();
  }

  /**
   * Module to include in the dagger graph when there are no app-specific configuration and {@link EmptyAppConfig} should be used.
   */
  @Module
  interface NoConfigModule {

    @Provides
    @Singleton
    static Class<? extends AppConfig> provideAppConfigClass() {
      return EmptyAppConfig.class;
    }

    @Provides
    @Singleton
    static MonitoringConfig provideMonitoringConfig() {
      return _MonitoringConfig.builder().build();
    }

  }

}
