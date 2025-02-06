package dev.apres.scaffolding.app.bootstrap;

import java.util.Set;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.EmptyAppConfig;
import dev.apres.scaffolding.config.manager.ConfigManager;
import dev.apres.scaffolding.config.manager.ConfigModule;
import dev.apres.scaffolding.config.manager.ConfigModule.Config;
import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.lifecycle.DependencyModule;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.TerminatorModule;
import dev.apres.scaffolding.logging.log4j2.Log4j2Module;
import dev.apres.scaffolding.monitoring.MonitoringConfig;
import dev.apres.scaffolding.monitoring.MonitoringModule;
import dev.apres.scaffolding.monitoring._MonitoringConfig;
import dev.apres.scaffolding.monitoring.prometheus.PrometheusModule;
import dev.apres.scaffolding.monitoring.prometheus.PrometheusModule.PrometheusServerModule;
import dev.apres.scaffolding.rest.javalin.JavalinModule;
import dev.apres.scaffolding.rest.javalin.cors.CorsModule;
import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.JavalinMetricsEndpointModule;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.converter.JacksonConverterModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule;
import dev.apres.scaffolding.tracing.otel.OtelModule.OtelDefaultModule;
import dev.apres.scaffolding.version.Version;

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
        SystemShutdownModule.class,
        DependencyModule.class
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

  /**
   * Default module providing the version of the application, using the {@link Version} annotated with {@link Config}.
   */
  @Module
  interface DefaultVersionModule {

    @Provides
    @Singleton
    static Version provideConfigVersion(@Config Version version) {
      return version;
    }

  }

  /**
   * Default module to include using Log4j2 for logging, prometheus for metrics and Open Telemetry for tracing.
   */
  @Module(
      includes = {
          Log4j2Module.class,
          PrometheusServerModule.class,
          OtelDefaultModule.class,
          DefaultVersionModule.class
      }
  )
  interface DefaultObservabilityModule {}

  /**
   * Default module to include using Log4j2 for logging, prometheus for metrics and Open Telemetry for tracing in a REST app.
   */
  @Module(
      includes = {
          Log4j2Module.class,
          PrometheusModule.class,
          OtelDefaultModule.class,
          JavalinModule.class,
          JavalinMetricsEndpointModule.class,
          DefaultVersionModule.class,
          CorsModule.class
      }
  )
  interface DefaultRestAppModule {}

}
