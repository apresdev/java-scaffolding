package dev.apres.scaffolding.monitoring.prometheus;

import java.time.Duration;
import javax.annotation.Nonnull;

import io.micrometer.prometheusmetrics.PrometheusConfig;

import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.model.annotation.Model.PropertyType;
import dev.apres.scaffolding.monitoring.MonitoringConfig;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

@Model(typeIdentifier = "prometheus")
public interface PrometheusMonitoringConfig extends MonitoringConfig {

  @Property(description = "Whether metric descriptions are included in the response")
  default boolean description() {
    return false;
  }

  @Property(description = "The step size to use in computing windowed statistics like max, should be aligned with the scrape interval")
  @Nonnull
  default UnitQuantity<DurationUnit> step() {
    return new UnitQuantity<>(1, DurationUnit.MINUTE);
  }

  @Nonnull
  default PrometheusServerConfig server() {
    return _PrometheusServerConfig.builder().build();
  }

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  default DelegatePrometheusConfig micrometer() {
    return new DelegatePrometheusConfig(step(), description());
  }

  @Model
  interface PrometheusServerConfig extends Config {

    default boolean enabled() {
      return false;
    }

    @Nonnull
    default String path() {
      return "/";
    }

    @Nonnull
    @SuppressWarnings("PMD.AvoidUsingHardCodedIP")
    default String bind() {
      return "0.0.0.0";
    }

    @Nonnull
    default int port() {
      return 8080;
    }

  }

  record DelegatePrometheusConfig(@Nonnull Duration step, boolean description) implements PrometheusConfig {

    DelegatePrometheusConfig(@Nonnull UnitQuantity<DurationUnit> step, boolean description) {
      this(step.unit().toDuration(step.quantity()), description);
    }

    @Override
    public String get(String key) {
      if ("prometheus.descriptions".equals(key)) {
        return String.valueOf(description());
      }
      return null;
    }

  }

}
