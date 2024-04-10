package dev.apres.scaffolding.monitoring;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.ImmutableList;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmCompilationMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmHeapPressureMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmInfoMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;

import dev.apres.scaffolding.monitoring.MonitoringConfig.JvmMonitoringConfig;

@Singleton
/* default */ class JvmMetricsBinder implements MetricsBinder {

  @Inject
  /* default */ JvmMetricsBinder() {
    super();
  }

  @SuppressWarnings("PMD.CloseResource")
  @Override
  @Nonnull
  public Iterable<AutoCloseable> bind(@Nonnull MeterRegistry registry, @Nonnull MonitoringConfig config) {
    JvmMonitoringConfig jvm = config.jvm();
    ImmutableList.Builder<AutoCloseable> closeables = ImmutableList.builder();
    if (jvm.classLoader()) {
      new ClassLoaderMetrics().bindTo(registry);
    }
    if (jvm.memory()) {
      new JvmMemoryMetrics().bindTo(registry);
    }
    if (jvm.garbageCollection()) {
      JvmGcMetrics gc = new JvmGcMetrics();
      closeables.add(gc);
      gc.bindTo(registry);
    }
    if (jvm.heapPressure()) {
      JvmHeapPressureMetrics heapPressure = new JvmHeapPressureMetrics();
      closeables.add(heapPressure);
      heapPressure.bindTo(registry);
    }
    if (jvm.compilation()) {
      new JvmCompilationMetrics().bindTo(registry);
    }
    if (jvm.threads()) {
      new JvmThreadMetrics().bindTo(registry);
    }
    if (jvm.info()) {
      new JvmInfoMetrics().bindTo(registry);
    }
    return closeables.build();
  }

}
