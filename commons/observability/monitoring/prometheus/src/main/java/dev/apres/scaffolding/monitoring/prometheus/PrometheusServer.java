package dev.apres.scaffolding.monitoring.prometheus;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.monitoring.prometheus.PrometheusMonitoringConfig.PrometheusServerConfig;

@Singleton
/* default */ class PrometheusServer implements Initializable, Terminable {

  private static final int OK = 200;

  private final PrometheusServerConfig config;
  private final PrometheusMeterRegistry registry;
  private HttpServer server;

  @Inject
  /* default */ PrometheusServer(PrometheusServerConfig config, PrometheusMeterRegistry registry) {
    super();
    this.config = config;
    this.registry = registry;
  }

  @Override
  public void init() {
    if (config.enabled()) {
      try {
        server = HttpServer.create(new InetSocketAddress(config.bind(), config.port()), 0);
        server.createContext(config.path(), this::handle);
        new Thread(server::start, "Prometheus HTTP scrape server").start();
      } catch (IOException e) {
        throw new ConfigurationException(SimpleMessage.of("Error starting Prometheus HTTP scrape server with {}", config), e);
      }
    }
  }

  @Override
  public void terminate() {
    if (server != null) {
      server.stop(1);
    }
  }

  @Override
  @Inject
  public void register(@Nonnull Terminator terminator) {
    terminator.register(this, Priority.LOW);
  }

  private void handle(HttpExchange httpExchange) throws IOException {
    byte[] response = registry.scrape().getBytes(Defaults.DEFAULT_CHARSET);
    httpExchange.sendResponseHeaders(OK, response.length);
    try (OutputStream os = httpExchange.getResponseBody()) {
      os.write(response);
    }
  }

}
