package io.lavyzon.commons.app.bootstrap;

import java.util.Set;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.Multibinds;

import io.lavyzon.commons.config.AppConfig;
import io.lavyzon.commons.config.EmptyAppConfig;
import io.lavyzon.commons.config.manager.ConfigManager;
import io.lavyzon.commons.config.manager.ConfigModule;
import io.lavyzon.commons.date.DatesModule;
import io.lavyzon.commons.lifecycle.Initializable;
import io.lavyzon.commons.lifecycle.TerminatorModule;
import io.lavyzon.commons.monitoring.MonitoringConfig;
import io.lavyzon.commons.monitoring.MonitoringModule;
import io.lavyzon.commons.monitoring._MonitoringConfig;
import io.lavyzon.commons.serde.jackson.DefaultJacksonModule;
import io.lavyzon.commons.serde.jackson.converter.JacksonConverterModule;
import io.lavyzon.commons.serde.jackson.yaml.YamlModule;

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
