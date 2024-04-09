package dev.apres.scaffolding.tracing;

import java.util.Set;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;
import io.micrometer.core.instrument.observation.DefaultMeterObservationHandler;
import io.micrometer.observation.GlobalObservationConvention;
import io.micrometer.observation.ObservationFilter;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.observation.ObservationPredicate;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.handler.TracingAwareMeterObservationHandler;

import dev.apres.scaffolding.monitoring.MonitoringManager;

@Module
public interface TracingModule {

  @Binds
  TracingManager bindMicrometerManager(MicrometerTracingManager manager);

  @Multibinds
  Set<ObservationHandler<?>> bindObservationHandlers();

  @Multibinds
  Set<ObservationFilter> bindObservationFilters();

  @Multibinds
  Set<ObservationPredicate> bindObservationPredicates();

  @Multibinds
  Set<GlobalObservationConvention<?>> bindObservationConventions();

  @Provides
  @IntoSet
  static ObservationHandler<?> provideMeterObservationHandler(MonitoringManager manager, Tracer tracer) {
    return new TracingAwareMeterObservationHandler<>(new DefaultMeterObservationHandler(manager.registry()), tracer);
  }

}
