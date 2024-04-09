package dev.apres.scaffolding.tracing;

import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.micrometer.observation.GlobalObservationConvention;
import io.micrometer.observation.ObservationFilter;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.observation.ObservationPredicate;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.ObservationRegistry.ObservationConfig;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.handler.DefaultTracingObservationHandler;
import io.micrometer.tracing.handler.PropagatingReceiverTracingObservationHandler;
import io.micrometer.tracing.handler.PropagatingSenderTracingObservationHandler;
import io.micrometer.tracing.propagation.Propagator;

@Singleton
/* default */ class MicrometerTracingManager implements TracingManager {

  private final ObservationRegistry registry;
  private final Tracer tracer;

  @Inject
  /* default */ MicrometerTracingManager(
      Set<ObservationHandler<?>> observationHandlers,
      Set<ObservationFilter> observationFilters,
      Set<GlobalObservationConvention<?>> observationConventions,
      Set<ObservationPredicate> observationPredicates,
      Tracer tracer,
      Propagator propagator
  ) {
    super();
    this.registry = ObservationRegistry.create();
    this.tracer = tracer;
    ObservationConfig config = registry.observationConfig();
    observationHandlers.forEach(config::observationHandler);
    observationFilters.forEach(config::observationFilter);
    observationConventions.forEach(config::observationConvention);
    observationPredicates.forEach(config::observationPredicate);

    // add default handlers when sending/receiving
    config.observationHandler(new ObservationHandler.FirstMatchingCompositeObservationHandler(
        new PropagatingSenderTracingObservationHandler<>(tracer, propagator),
        new PropagatingReceiverTracingObservationHandler<>(tracer, propagator),
        new DefaultTracingObservationHandler(tracer)
    ));
  }

  @Override
  public ObservationRegistry registry() {
    return registry;
  }

  @Nonnull
  @Override
  public Tracer tracer() {
    return tracer;
  }

}
