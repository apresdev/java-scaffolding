package io.lavyzon.commons.monitoring.prometheus;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheus.PrometheusMeterRegistry;

import io.lavyzon.commons.Defaults;
import io.lavyzon.commons.config.ConfigurationException;
import io.lavyzon.commons.lifecycle.Initializable;
import io.lavyzon.commons.lifecycle.Terminable;
import io.lavyzon.commons.lifecycle.Terminator;
import io.lavyzon.commons.lifecycle.Terminator.Priority;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.monitoring.prometheus.PrometheusMonitoringConfig.PrometheusServerConfig;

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
