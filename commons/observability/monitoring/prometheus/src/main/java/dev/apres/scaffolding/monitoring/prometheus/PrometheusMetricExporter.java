package dev.apres.scaffolding.monitoring.prometheus;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import io.prometheus.client.exporter.common.TextFormat;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.monitoring.MetricExporter;

@Singleton
/* default */ class PrometheusMetricExporter implements MetricExporter {

  private final PrometheusMeterRegistry registry;

  @Inject
  /* default */ PrometheusMetricExporter(PrometheusMeterRegistry registry) {
    super();
    this.registry = registry;
  }

  @Nonnull
  @Override
  public String contentType() {
    return TextFormat.CONTENT_TYPE_004;
  }

  @Nonnull
  @Override
  public byte[] metrics() {
    return registry.scrape().getBytes(Defaults.DEFAULT_CHARSET);
  }

}
