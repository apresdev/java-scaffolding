package dev.apres.scaffolding.rest.javalin.admin;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.AdminEndpoint;

@Module
public interface AdminModule {

  String HEALTH_PATH = "/v1/health";

  @Provides
  @IntoSet
  static Endpoint provideHealthCheckEndpoint(HealthCheck healthCheck) {
    return new Endpoint(HandlerType.GET, HEALTH_PATH, healthCheck::healthCheck);
  }

  @Provides
  @IntoSet
  @AdminEndpoint
  static String provideHealthCheckEndpointPath() {
    return HEALTH_PATH;
  }

}
