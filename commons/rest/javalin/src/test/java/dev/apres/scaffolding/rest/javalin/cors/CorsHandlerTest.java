package dev.apres.scaffolding.rest.javalin.cors;

import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CorsHandlerTest extends BaseCorsHandlerTest {

  @Override
  List<String> hosts() {
    return List.of("test.com", "http://apres.dev");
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
  @ValueSource(strings = { "https://test.com", "http://apres.dev" })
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

  @Test
  void testBadOrigin() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .GET()
            .header("Origin", "http://bad.com")
            .build(),
        stringBody()
    );
    assertNoHeaders(response);
  }

  @Test
  void testBadScheme() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .GET()
            .header("Origin", "http://test.com")
            .build(),
        stringBody()
    );
    assertNoHeaders(response);
  }

  @ParameterizedTest
  @ValueSource(strings = { "https://test.com", "http://apres.dev" })
  void testOptions(String origin) throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .method("OPTIONS", BodyPublishers.noBody())
            .header("Origin", origin)
            .build(),
        stringBody()
    );
    assertOrigin(response, origin);
  }

  @ParameterizedTest
  @ValueSource(strings = { "https://test.com", "http://apres.dev" })
  void testOptionsWithRequestHeaderAndMethod(String origin) throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .method("OPTIONS", BodyPublishers.noBody())
            .header("Origin", origin)
            .headers("Access-Control-Request-Method", "GET")
            .headers("Access-Control-Request-Headers", "Authorization,Content-Type")
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "");
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Origin")).isPresent();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Origin")).hasValue(origin);
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Headers")).isPresent();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Headers")).hasValue("Authorization,Content-Type");
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Methods")).isPresent();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Methods")).hasValue("GET");
  }

  @Test
  void testOptionsBadOrigin() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .method("OPTIONS", BodyPublishers.noBody())
            .header("Origin", "http://bad.com")
            .build(),
        stringBody()
    );
    assertNoHeaders(response);
  }

  @Test
  void testOptionsNoOrigin() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("cors"))
            .method("OPTIONS", BodyPublishers.noBody())
            .build(),
        stringBody()
    );
    assertNoHeaders(response);
  }

}
