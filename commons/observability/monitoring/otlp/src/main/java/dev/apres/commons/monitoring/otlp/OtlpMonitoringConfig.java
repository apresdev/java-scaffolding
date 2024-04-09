package dev.apres.commons.monitoring.otlp;

import java.util.Map;
import javax.annotation.Nonnull;

import io.micrometer.registry.otlp.OtlpConfig;

import dev.apres.commons.model.annotation.Model;
import dev.apres.commons.model.annotation.Model.Property;
import dev.apres.commons.model.annotation.Model.PropertyType;
import dev.apres.commons.model.annotation.Model.Transient;
import dev.apres.commons.monitoring.MonitoringConfig;
import dev.apres.commons.unit.DurationUnit;
import dev.apres.commons.unit.UnitQuantity;

@Model
public interface OtlpMonitoringConfig extends MonitoringConfig {

  @Nonnull
  String url();

  @Nonnull
  @Property(alias = "step")
  default UnitQuantity<DurationUnit> interval() {
    return new UnitQuantity<>(1, DurationUnit.MINUTE);
  }

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  default Map<String, String> otlp() {
    UnitQuantity<DurationUnit> interval = interval();
    return Map.of(
        "url", url(),
        "step", interval.unit().toDuration(interval.quantity()).toString()
    );
  }

  @Nonnull
  @Property(type = PropertyType.COMPUTED)
  @Transient
  default OtlpConfig micrometer() {
    return this::get;
  }

}
