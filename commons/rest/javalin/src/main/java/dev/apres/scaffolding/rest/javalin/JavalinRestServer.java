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
import dev.apres.scaffolding.sort.Sortable;

@Singleton
/* default */ class JavalinRestServer extends LogAwareSingleton implements RestServer {

  private final RestConfig config;
  private final Set<Consumer<JavalinConfig>> configConsumers;
  private final Set<Endpoint> endpoints;
  private final Set<OrderedHandler> handlers;
  private final Set<Consumer<Javalin>> appConsumers;

  private Javalin server;

  @Inject
  /* default */ JavalinRestServer(
      RestConfig config,
      Set<Consumer<JavalinConfig>> configConsumers,
      Set<Endpoint> endpoints,
      Set<OrderedHandler> handlers,
      Set<Consumer<Javalin>> appConsumers
  ) {
    super();
    this.config = config;
    this.configConsumers = configConsumers;
    this.endpoints = endpoints;
    this.handlers = handlers;
    this.appConsumers = appConsumers;
  }

  @Override
  public void init() {
    server = create(configConsumers, endpoints, handlers, appConsumers);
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

  /* default */ static Javalin create(
      Iterable<? extends Consumer<JavalinConfig>> configConsumers,
      Iterable<? extends Endpoint> endpoints,
      Iterable<? extends OrderedHandler> handlers,
      Iterable<? extends Consumer<Javalin>> appConsumers
  ) {
    Javalin app = Javalin.create(cfg -> configure(cfg, configConsumers));
    for (Endpoint endpoint : endpoints) {
      app.addEndpoint(endpoint);
    }
    for (OrderedHandler handler : Sortable.sort(handlers)) {
      app.addEndpoint(handler.handler());
    }
    for (Consumer<Javalin> appConsumer : appConsumers) {
      appConsumer.accept(app);
    }
    return app;
  }

  private static void configure(JavalinConfig javalinConfig, Iterable<? extends Consumer<JavalinConfig>> configConsumers) {
    for (Consumer<JavalinConfig> configConsumer : configConsumers) {
      configConsumer.accept(javalinConfig);
    }
  }

}
