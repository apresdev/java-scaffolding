package dev.apres.scaffolding.monitoring.prometheus;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.common.base.Splitter;
import com.google.common.truth.Truth;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class PrometheusMetricExporterTest extends BaseTest {

  private PrometheusMetricExporter exporter;

  @BeforeEach
  void beforeEach() throws Exception {
    PrometheusMeterRegistry registry = PrometheusModule.providePrometheusMeterRegistry(_PrometheusMonitoringConfig.builder().build());
    Gauge.builder("test.gauge", () -> 12L)
        .description("test gauge")
        .register(registry);
    registry.timer("test.timer").record(Duration.ofSeconds(2));
    exporter = new PrometheusMetricExporter(registry);
  }

  @Test
  void testMetrics() throws Exception {
    Truth.assertThat(Splitter.on("\n").splitToList(new String(exporter.metrics(), StandardCharsets.UTF_8)))
        .containsExactly(
            "# HELP test_gauge  ",
            "# TYPE test_gauge gauge",
            "test_gauge 12.0",
            "# HELP test_timer_seconds_max  ",
            "# TYPE test_timer_seconds_max gauge",
            "test_timer_seconds_max 2.0",
            "# HELP test_timer_seconds  ",
            "# TYPE test_timer_seconds summary",
            "test_timer_seconds_count 1",
            "test_timer_seconds_sum 2.0",
            ""
        );
  }

  @Test
  void testContentType() throws Exception {
    Truth.assertThat(exporter.contentType()).isEqualTo("text/plain; version=0.0.4; charset=utf-8");
  }

}
