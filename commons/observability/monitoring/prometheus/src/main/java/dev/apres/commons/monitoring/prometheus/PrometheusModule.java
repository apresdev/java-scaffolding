package dev.apres.scaffolding.monitoring.prometheus;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import io.micrometer.prometheus.PrometheusRenameFilter;

import dev.apres.scaffolding.lifecycle.Initializable;

@Module
public interface PrometheusModule {

  @Binds
  @IntoSet
  MeterRegistry bindPrometheusMeterRegistry(PrometheusMeterRegistry registry);

  @Provides
  @Singleton
  static PrometheusMeterRegistry providePrometheusMeterRegistry(PrometheusMonitoringConfig config) {
    PrometheusMeterRegistry registry = new PrometheusMeterRegistry(config.micrometer());
    registry.config().meterFilter(new PrometheusRenameFilter());
    return registry;
  }

  @Module(includes = PrometheusModule.class)
  interface PrometheusServerModule {

    @Binds
    @IntoSet
    Initializable bindPrometheusServer(PrometheusServer server);

  }

}
