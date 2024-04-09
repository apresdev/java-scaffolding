package dev.apres.scaffolding.monitoring;

import javax.annotation.Nonnull;

import io.micrometer.core.instrument.MeterRegistry;

@FunctionalInterface
public interface MonitoringManager {

  /**
   * The micrometer meter registry where metrics should be registered.
   */
  @Nonnull
  MeterRegistry registry();

}
