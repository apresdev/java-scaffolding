package dev.apres.scaffolding.rest.javalin.observability;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.transport.ReceiverContext;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;

import dev.apres.scaffolding.tracing.TracingManager;

@Singleton
/* default */ class TracingFilter {

  private static final String OBSERVATION = "__observation";

  private final Tracer tracer;
  private final Propagator propagator;
  private final ObservationRegistry observationRegistry;

  @Inject
  /* default */ TracingFilter(TracingManager tracingManager, Propagator propagator) {
    super();
    this.tracer = tracingManager.tracer();
    this.propagator = propagator;
    this.observationRegistry = tracingManager.registry();
  }

  /* default */ void start(Context context) {
    Observation observation = Observation.start("rest", () -> new RestContext(context), observationRegistry)
        .lowCardinalityKeyValue("method", context.method().name())
        .highCardinalityKeyValue("path", context.path());
    observation.openScope();
    context.attribute(OBSERVATION, observation);
  }

  /* default */ void stop(Context context) {
    Span span = tracer.currentSpan();
    if (span != null) {
      propagator.inject(span.context(), context, Context::header);
    }
    Observation observation = context.attribute(OBSERVATION);
    if (observation != null) {
      observation.lowCardinalityKeyValue("status", context.status().name());
      observation.stop();
      context.attribute(OBSERVATION, null);
    }
  }

  private static class RestContext extends ReceiverContext<Context> {

    private final Context context;

    /* default */ RestContext(Context context) {
      super(Context::header);
      this.context = context;
    }

    @Override
    @Nonnull
    public Context getCarrier() {
      return context;
    }

  }

}
