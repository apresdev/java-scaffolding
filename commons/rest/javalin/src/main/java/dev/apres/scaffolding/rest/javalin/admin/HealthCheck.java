package dev.apres.scaffolding.rest.javalin.admin;

import java.util.List;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.collect.ImmutableList;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.lifecycle.Dependency;
import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.lifecycle.DependencyRegistry;

@Singleton
/* default */ class HealthCheck {

  private final DependencyRegistry dependencyRegistry;

  @Inject
  /* default */ HealthCheck(DependencyRegistry dependencyRegistry) {
    super();
    this.dependencyRegistry = dependencyRegistry;
  }

  /* default */ void healthCheck(Context context) {
    context.json("ok");
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
    /* default */ void dependencyCheck(Context context) {
    ImmutableList.Builder<Status> statuses = ImmutableList.builder();
    boolean healthy = true;
    for (Dependency dependency : dependencyRegistry.dependencies()) {
      try {
        Status status = dependency.check();
        healthy &= status.healthy();
        statuses.add(status);
      } catch (RuntimeException e) {
        healthy = false;
        statuses.add(new Status(
            dependency.getClass(),
            dependency.toString(),
            false,
            "Error running dependency check",
            e
        ));
      }
    }
    context.status(healthy ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR);
    context.json(new DependencyCheck(healthy, statuses.build()));
  }

  private record DependencyCheck(boolean healthy, @Nonnull List<Status> dependenciesStatus) {}

}
