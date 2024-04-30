package dev.apres.scaffolding.rest.javalin.observability;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;
import io.javalin.router.Endpoint;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.javalin.TestRest;

class HeaderFilterTest extends TestRest {

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(new Endpoint(HandlerType.GET, "/headers", ctx -> ctx.status(HttpStatus.OK)));
  }

  @Test
  void testLogBody() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("headers"))
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "");
    Truth.assertThat(response.headers().firstValue("x-apres-server")).isPresent();
    Truth.assertThat(response.headers().firstValue("x-apres-version")).hasValue("1.2.3#456@2009-02-13T23:31:30.123, revision: rev");
  }

}
