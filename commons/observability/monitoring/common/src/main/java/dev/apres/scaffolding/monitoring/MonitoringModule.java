package dev.apres.scaffolding.monitoring;

import java.util.Map;
import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;
import io.micrometer.core.instrument.MeterRegistry;

@Module
public interface MonitoringModule {

  @Binds
  MonitoringManager bindMicrometerManager(MicrometerMonitoringManager manager);

  @Multibinds
  Set<MeterRegistry> bindMeterRegistries();

  @Multibinds
  Map<String, MetricExporter> bindMetricExporters();

  @Binds
  @IntoSet
  MetricsBinder bindJvmMetricsBinder(JvmMetricsBinder jvm);

  @Binds
  @IntoSet
  MetricsBinder bindSystemMetricsBinder(SystemMetricsBinder system);

  @Binds
  @IntoSet
  MetricsBinder bindLogMetricsBinder(LogMetricsBinder log);

}
