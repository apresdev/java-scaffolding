package dev.apres.scaffolding.rest.javalin.cors;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CorsHandlerAnyHostTest extends BaseCorsHandlerTest {

  @Override
  List<String> hosts() {
    return List.of("*");
  }

  @Test
  void testNoOrigin() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .GET()
            .build(),
        stringBody()
    );
    assertNoHeaders(response);
  }

  @ParameterizedTest
  @ValueSource(strings = { "http://test.com", "http://apres.dev", "http://any.com", "http://localhost" })
  void testOrigin(String origin) throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .GET()
            .header("Origin", origin)
            .build(),
        stringBody()
    );
    assertOrigin(response, origin);
  }

}
