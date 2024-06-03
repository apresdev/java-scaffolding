package dev.apres.scaffolding.monitoring.prometheus;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Random;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableList;
import com.google.common.truth.Truth;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.test.BaseTest;

class PrometheusServerTest extends BaseTest {

  private static final int PORT = new Random().nextInt(1024, Short.MAX_VALUE);

  @Mock
  private Terminator terminator;
  private PrometheusServer server;

  @BeforeEach
  void beforeEach() throws Exception {
    server = server(_PrometheusMonitoringConfig.builder()
                        .server(_PrometheusServerConfig.builder()
                                    .enabled(true)
                                    .port(PORT)
                                    .build())
                        .build());
  }

  @AfterEach
  void afterEach() throws Exception {
    server.terminate();
  }

  @Test
  void testRegister() throws Exception {
    server.register(terminator);
    verify(terminator).register(server, Priority.LOW);
  }

  @Test
  void testInit() throws Exception {
    server.init();
    HttpResponse<Stream<String>> metrics = scrape();
    Truth.assertThat(metrics.statusCode()).isEqualTo(200);
    Truth.assertThat(ImmutableList.copyOf(metrics.body().iterator())).containsExactly(
        "# HELP test_gauge  ",
        "# TYPE test_gauge gauge",
        "test_gauge 12.0",
        "# HELP test_timer_seconds_max  ",
        "# TYPE test_timer_seconds_max gauge",
        "test_timer_seconds_max 2.0",
        "# HELP test_timer_seconds  ",
        "# TYPE test_timer_seconds summary",
        "test_timer_seconds_count 1",
        "test_timer_seconds_sum 2.0"
    );
  }

  @Test
  void testInitDisabled() throws Exception {
    server = server(_PrometheusMonitoringConfig.builder()
                        .server(_PrometheusServerConfig.builder()
                                    .port(PORT)
                                    .build())
                        .build());
    server.init();
    Assertions.assertThrows(ConnectException.class, this::scrape);
  }

  @Test
  void testInitWithDescription() throws Exception {
    server = LogAwareSingleton.build(() -> server(
        _PrometheusMonitoringConfig.builder()
            .server(_PrometheusServerConfig.builder()
                        .enabled(true)
                        .port(PORT)
                        .build())
            .description(true)
            .build()
    ));
    server.init();
    HttpResponse<Stream<String>> metrics = scrape();
    Truth.assertThat(metrics.statusCode()).isEqualTo(200);
    Truth.assertThat(ImmutableList.copyOf(metrics.body().iterator())).containsExactly(
        "# HELP test_gauge test gauge",
        "# TYPE test_gauge gauge",
        "test_gauge 12.0",
        "# HELP test_timer_seconds_max  ",
        "# TYPE test_timer_seconds_max gauge",
        "test_timer_seconds_max 2.0",
        "# HELP test_timer_seconds  ",
        "# TYPE test_timer_seconds summary",
        "test_timer_seconds_count 1",
        "test_timer_seconds_sum 2.0"
    );
  }

  @Test
  void testInitException() throws Exception {
    staticMock(HttpServer.class).when(() -> HttpServer.create(any(), eq(0)))
        .thenThrow(new IOException("error"));
    Assertions.assertThrows(ConfigurationException.class, server::init);
  }

  private PrometheusServer server(PrometheusMonitoringConfig config) {
    PrometheusMeterRegistry registry = PrometheusModule.providePrometheusMeterRegistry(config);
    Gauge.builder("test.gauge", () -> 12L)
        .description("test gauge")
        .register(registry);
    registry.timer("test.timer").record(Duration.ofSeconds(2));
    return new PrometheusServer(config.server(), registry);
  }

  private HttpResponse<Stream<String>> scrape() throws Exception {
    return HttpClient.newHttpClient()
        .send(
            HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + PORT))
                .build(),
            responseInfo -> HttpResponse.BodySubscribers.ofLines(Defaults.DEFAULT_CHARSET)
        );
  }

}
