package dev.apres.scaffolding.rest.javalin;

import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.rest.RestConfig;
import dev.apres.scaffolding.rest.RestServer;

@Singleton
/* default */ class JavalinRestServer extends LogAwareSingleton implements RestServer {

  private final RestConfig config;
  private final Set<Consumer<JavalinConfig>> configConsumers;
  private final Set<Endpoint> endpoints;

  private Javalin server;

  @Inject
  /* default */ JavalinRestServer(
      RestConfig config,
      Set<Consumer<JavalinConfig>> configConsumers,
      Set<Endpoint> endpoints
  ) {
    super();
    this.config = config;
    this.configConsumers = configConsumers;
    this.endpoints = endpoints;
  }

  @Override
  public void init() {
    server = Javalin.create(this::configure);
    for (Endpoint endpoint : endpoints) {
      server.addEndpoint(endpoint);
    }
    server.start(config.port());
    log().info("Started HTTP server on port {}", server.port());
  }

  @Override
  public void terminate() {
    if (server != null) {
      server.stop();
    }
  }

  @Inject
  @Override
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Priority.HIGH);
  }

  private void configure(JavalinConfig javalinConfig) {
    for (Consumer<JavalinConfig> configConsumer : configConsumers) {
      configConsumer.accept(javalinConfig);
    }
  }

}
