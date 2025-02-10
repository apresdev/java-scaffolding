package dev.apres.scaffolding.rest.javalin.admin;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.concurrent.ThreadDumpModule;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.AdminEndpoint;

@Module(includes = ThreadDumpModule.class)
public interface AdminModule {

  String HEALTH_PATH = "/v1/health";
  String DEPENDENCY_CHECK_PATH = "/v1/dependency-check";
  String THREAD_DUMP_PATH = "/v1/thread-dump";
  String CONFIG_PATH = "/v1/config";
  String CONFIG_PROPERTY = "property";

  @Provides
  @IntoSet
  static Endpoint provideHealthCheckEndpoint(HealthCheck healthCheck) {
    return new Endpoint(HandlerType.GET, HEALTH_PATH, healthCheck::healthCheck);
  }

  @Provides
  @IntoSet
  static Endpoint provideDependencyCheckEndpoint(HealthCheck healthCheck) {
    return new Endpoint(HandlerType.GET, DEPENDENCY_CHECK_PATH, healthCheck::dependencyCheck);
  }

  @Provides
  @IntoSet
  static Endpoint provideThreadDumpEndpoint(ThreadDumpEndpoint threadDump) {
    return new Endpoint(HandlerType.GET, THREAD_DUMP_PATH, threadDump::threadDump);
  }

  @Provides
  @IntoSet
  static Endpoint provideGetConfigOperation(ConfigEndpoint endpoint) {
    return new Endpoint(HandlerType.GET, CONFIG_PATH, endpoint::get);
  }

  @Provides
  @IntoSet
  static Endpoint provideGetConfigPropertyOperation(ConfigEndpoint endpoint) {
    return new Endpoint(HandlerType.GET, Messages.format("{}/{{}}", CONFIG_PATH, CONFIG_PROPERTY), endpoint::getProperty);
  }

  @Provides
  @IntoSet
  static Endpoint provideUpdateConfigOperation(ConfigEndpoint endpoint) {
    return new Endpoint(HandlerType.PUT, Messages.format("{}/{{}}", CONFIG_PATH, CONFIG_PROPERTY), endpoint::update);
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
