package dev.apres.scaffolding.monitoring;

import java.nio.file.Paths;
import java.util.List;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.system.DiskSpaceMetrics;
import io.micrometer.core.instrument.binder.system.FileDescriptorMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.binder.system.UptimeMetrics;

import dev.apres.scaffolding.monitoring.MonitoringConfig.SystemMonitoringConfig;

@Singleton
/* default */ class SystemMetricsBinder implements MetricsBinder {

  @Inject
  /* default */ SystemMetricsBinder() {
    super();
  }

  @Override
  @Nonnull
  public Iterable<AutoCloseable> bind(@Nonnull MeterRegistry registry, @Nonnull MonitoringConfig config) {
    SystemMonitoringConfig system = config.system();
    if (system.processor()) {
      new ProcessorMetrics().bindTo(registry);
    }
    for (String disk : system.disks()) {
      new DiskSpaceMetrics(Paths.get(disk).toFile()).bindTo(registry);
    }
    if (system.fileDescriptors()) {
      new FileDescriptorMetrics().bindTo(registry);
    }
    if (system.uptime()) {
      new UptimeMetrics().bindTo(registry);
    }
    return List.of();
  }

}
