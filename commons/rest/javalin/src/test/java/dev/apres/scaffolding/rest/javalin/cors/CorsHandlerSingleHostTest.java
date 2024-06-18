package dev.apres.scaffolding.rest.javalin.cors;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;

class CorsHandlerSingleHostTest extends BaseCorsHandlerTest {

  @Override
  List<String> hosts() {
    return List.of("http://apres.dev");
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

  @Test
  void testOrigin() throws Exception {
    String origin = "http://apres.dev";
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .GET()
            .header("Origin", origin)
            .build(),
        stringBody()
    );
    assertOrigin(response, origin);
  }

  @Test
  void testBadOrigin() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .GET()
            .header("Origin", "http://test.com")
            .build(),
        stringBody()
    );
    assertNoHeaders(response);
  }

}
