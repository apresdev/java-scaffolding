package dev.apres.scaffolding.rest.javalin.admin;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;

@Module
public interface AdminModule {

  @Provides
  @IntoSet
  static Endpoint provideHealthCheckEndpoint(HealthCheck healthCheck) {
    return new Endpoint(HandlerType.GET, "/v1/health", healthCheck::healthCheck);
  }

}
