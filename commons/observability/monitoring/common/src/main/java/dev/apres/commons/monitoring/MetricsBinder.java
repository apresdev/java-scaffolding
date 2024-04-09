package dev.apres.scaffolding.monitoring;

import javax.annotation.Nonnull;

import io.micrometer.core.instrument.MeterRegistry;

public interface MetricsBinder {

  @Nonnull
  Iterable<AutoCloseable> bind(@Nonnull MeterRegistry registry, @Nonnull MonitoringConfig config);

}
