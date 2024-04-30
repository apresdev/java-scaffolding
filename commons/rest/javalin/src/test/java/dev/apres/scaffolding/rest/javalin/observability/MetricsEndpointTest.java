package dev.apres.scaffolding.rest.javalin.observability;

import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.truth.Truth;
import io.javalin.router.Endpoint;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.monitoring.MetricExporter;
import dev.apres.scaffolding.rest.javalin.ApiResponse;
import dev.apres.scaffolding.rest.javalin.ApiResponse.ApiStatus;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.rest.javalin._ApiResponse;
import dev.apres.scaffolding.rest.javalin.error.ApiError;
import dev.apres.scaffolding.rest.javalin.error._ApiError;
import dev.apres.scaffolding.rest.javalin.observability.JavalinObservabilityModule.JavalinMetricsEndpointModule;
import dev.apres.scaffolding.type.TypeWrapper;

class MetricsEndpointTest extends TestRest {

  @Mock
  private MetricExporter exporter1;
  @Mock
  private MetricExporter exporter2;

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(JavalinMetricsEndpointModule.provideMetricsEndpoint(new MetricsEndpoint(Map.of(
        "exporter1", exporter1,
        "exporter2", exporter2
    ))));
  }

  @Test
  void testMetrics() throws Exception {
    String metrics = """
                     metric1: 123
                     metric2: 4.56
                     """;
    when(exporter1.metrics()).thenReturn(metrics.getBytes(StandardCharsets.UTF_8));
    when(exporter1.contentType()).thenReturn("text/yaml");
    HttpResponse<String> response = request("v1/metrics/exporter1", stringBody());
    assertResponse(response, 200, metrics);
    Truth.assertThat(response.headers().firstValue("content-type")).hasValue("text/yaml");
  }

  @Test
  void testMetricsMissingExporter() throws Exception {
    HttpResponse<?> response = request("v1/metrics/missing", deserializedBody(TypeWrapper.builder(ApiResponse.class)
                                                                                  .addParameter(TypeWrapper.of(List.class, ApiError.class))
                                                                                  .build()));
    assertResponse(response, 400, _ApiResponse.builder()
        .status(ApiStatus.failure)
        .data(List.of(_ApiError.builder()
                          .message("missing_metrics_exporter")
                          .description("'missing' is not a valid metric exporter")
                          .build()))
        .build());
  }

}
