package dev.apres.scaffolding.tracing;

import javax.annotation.Nonnull;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;

public interface TracingManager {

  @Nonnull
  ObservationRegistry registry();

  @Nonnull
  Tracer tracer();

}
