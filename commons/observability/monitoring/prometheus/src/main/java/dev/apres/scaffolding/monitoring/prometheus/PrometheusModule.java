package dev.apres.scaffolding.monitoring.prometheus;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoMap;
import dagger.multibindings.IntoSet;
import dagger.multibindings.StringKey;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import io.micrometer.prometheusmetrics.PrometheusRenameFilter;

import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.monitoring.MetricExporter;

@Module
public interface PrometheusModule {

  @Binds
  @IntoSet
  MeterRegistry bindPrometheusMeterRegistry(PrometheusMeterRegistry registry);

  @Binds
  @IntoMap
  @StringKey("prometheus")
  MetricExporter bindPrometheusMetricExporter(PrometheusMetricExporter exporter);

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
