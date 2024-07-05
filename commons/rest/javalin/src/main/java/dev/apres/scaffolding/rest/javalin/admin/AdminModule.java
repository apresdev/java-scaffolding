package dev.apres.scaffolding.rest.javalin.admin;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.concurrent.ThreadDumpModule;
import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.AdminEndpoint;

@Module(includes = ThreadDumpModule.class)
public interface AdminModule {

  String HEALTH_PATH = "/v1/health";
  String THREAD_DUMP_PATH = "/v1/thread-dump";

  @Provides
  @IntoSet
  static Endpoint provideHealthCheckEndpoint(HealthCheck healthCheck) {
    return new Endpoint(HandlerType.GET, HEALTH_PATH, healthCheck::healthCheck);
  }

  @Provides
  @IntoSet
  static Endpoint provideThreadDumpEndpoint(ThreadDumpEndpoint threadDump) {
    return new Endpoint(HandlerType.GET, THREAD_DUMP_PATH, threadDump::threadDump);
  }

  @Provides
  @IntoSet
  @AdminEndpoint
  static String provideHealthCheckEndpointPath() {
    return HEALTH_PATH;
  }

  @Provides
  @IntoSet
  @AdminEndpoint
  static String provideThreadDumpEndpointPath() {
    return THREAD_DUMP_PATH;
  }

}
