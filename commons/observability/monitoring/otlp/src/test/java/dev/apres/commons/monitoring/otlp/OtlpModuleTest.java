package dev.apres.scaffolding.monitoring.otlp;

import java.net.InetSocketAddress;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.truth.Truth;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.core.instrument.MeterRegistry;
import io.opentelemetry.proto.metrics.v1.Metric;
import io.opentelemetry.proto.metrics.v1.MetricsData;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

class OtlpModuleTest extends BaseTest {

  private static final int PORT = new Random().nextInt(1024, Short.MAX_VALUE);

  @Test
  void testRegistry() throws Exception {
    AtomicInteger published = new AtomicInteger();
    HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
    server.createContext("/otlp", httpExchange -> {
      MetricsData metrics = MetricsData.parseFrom(httpExchange.getRequestBody().readAllBytes());
      httpExchange.sendResponseHeaders(200, 0);
      httpExchange.getResponseBody().close();
      Metric metric = metrics.getResourceMetrics(0).getScopeMetrics(0).getMetrics(0);
      Truth.assertThat(metric.getName()).isEqualTo("test.gauge");
      Truth.assertThat(metric.getGauge().getDataPoints(0).getAsDouble()).isEqualTo(12.0);
      published.incrementAndGet();
    });

    MeterRegistry registry = OtlpModule.provideOtlpMeterRegistry(_OtlpMonitoringConfig.builder()
                                                                     .url("http://localhost:" + PORT + "/otlp")
                                                                     .interval(new UnitQuantity<>(1, DurationUnit.SECOND))
                                                                     .build());
    try {
      server.start();
      registry.gauge("test.gauge", 12L);
      Thread.sleep(2000);
    } finally {
      registry.close();
      server.stop(0);
    }
    Truth.assertThat(published.get()).isAtLeast(1);
  }

}
