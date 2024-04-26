package dev.apres.scaffolding.rest.javalin.observability;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.Set;

import com.google.common.truth.Truth;
import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;
import io.javalin.router.Endpoint;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.tracing.TracingManager;

class TracingFilterTest extends TestRest {

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(new Endpoint(HandlerType.GET, "/trace", ctx -> {
      ctx.status(HttpStatus.OK);
    }));
  }

  @Test
  void testTraceWithParent() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("trace"))
            .header("traceparent", "00-0123456789abcdef0123456789abcdef-0123456789abcdef-01")
            .headers("baggage", "k1=v1,k2=v2,k3=v3")
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "");
    Optional<String> traceparent = response.headers().firstValue("traceparent");
    Truth.assertThat(traceparent).isPresent();
    Truth.assertThat(traceparent.get()).matches("00-0123456789abcdef0123456789abcdef-[0-9a-f]{16}-01");
    Truth.assertThat(response.headers().firstValue("baggage")).hasValue("k1=v1,k2=v2,k3=v3");
  }

  @Test
  void testTraceNoParent() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("trace"))
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "");
    Optional<String> traceparent = response.headers().firstValue("traceparent");
    Truth.assertThat(traceparent).isPresent();
    Truth.assertThat(traceparent.get()).matches("00-[0-9a-f]{32}-[0-9a-f]{16}-01");
    Truth.assertThat(response.headers().allValues("baggage")).isEmpty();
  }

  @Test
  void testStopNoTrace() throws Exception {
    TracingManager tracingManager = mock(TracingManager.class);
    Tracer tracer = mock(Tracer.class);
    when(tracingManager.tracer()).thenReturn(tracer);
    Propagator propagator = mock(Propagator.class);
    Context context = mock(Context.class);
    TracingFilter filter = LogAwareSingleton.build(() -> new TracingFilter(tracingManager, propagator));
    Assertions.assertDoesNotThrow(() -> filter.stop(context));
  }

}
