package dev.apres.scaffolding.monitoring;

import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.ImmutableList;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import io.micrometer.core.instrument.binder.logging.Log4j2Metrics;
import io.micrometer.core.instrument.binder.logging.LogbackMetrics;

import dev.apres.scaffolding.util.Classes;

@Singleton
/* default */ class LogMetricsBinder implements MetricsBinder {

  private enum LogFramework {

    LOG4J2("org.apache.logging.log4j.core.Logger", () -> new Log4j2Metrics()),
    LOGBACK("ch.qos.logback.classic.Logger", () -> new LogbackMetrics());

    private final String testClass;
    private final Supplier<? extends MeterBinder> meters;

    LogFramework(String testClass, Supplier<? extends MeterBinder> meters) {
      this.testClass = testClass;
      this.meters = meters;
    }

    /* default */ String testClass() {
      return testClass;
    }

    /* default */ MeterBinder meters() {
      return meters.get();
    }
  }

  @Inject
  /* default */ LogMetricsBinder() {
    super();
  }

  @Override
  @Nonnull
  public Iterable<AutoCloseable> bind(@Nonnull MeterRegistry registry, @Nonnull MonitoringConfig config) {
    ImmutableList.Builder<AutoCloseable> closeables = ImmutableList.builder();
    if (config.log()) {
      for (LogFramework logFramework : LogFramework.values()) {
        Classes.loadIfPresent(logFramework.testClass()).ifPresent(clazz -> bindLogMetrics(closeables, registry, logFramework.meters()));
      }
    }
    return closeables.build();
  }

  private void bindLogMetrics(ImmutableList.Builder<AutoCloseable> closeables, MeterRegistry registry, MeterBinder meters) {
    if (meters instanceof AutoCloseable autoCloseable) {
      closeables.add(autoCloseable);
    }
    meters.bindTo(registry);
  }

}
