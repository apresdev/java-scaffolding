package dev.apres.scaffolding.monitoring.otlp;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.registry.otlp.OtlpMeterRegistry;

@Module
public interface OtlpModule {

  @Binds
  @IntoSet
  MeterRegistry bindOtlpMeterRegistry(OtlpMeterRegistry registry);

  @Provides
  @Singleton
  static OtlpMeterRegistry provideOtlpMeterRegistry(OtlpMonitoringConfig config) {
    return new OtlpMeterRegistry(config.micrometer(), Clock.SYSTEM);
  }

}
