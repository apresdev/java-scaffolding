package dev.apres.scaffolding.rest.javalin;

import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.util.Set;

import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;
import io.javalin.router.Endpoint.Companion.EndpointBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.log.LogAwareSingleton;

class JavalinRestServerTest extends TestRest {

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(
        new EndpointBuilder(HandlerType.GET, "/test")
            .handler(ctx -> ctx.json("test")),
        new EndpointBuilder(HandlerType.POST, "/test")
            .handler(ctx -> ctx.json(ctx.bodyAsBytes().length))
    );
  }

  @Test
  void testEndpoint() throws Exception {
    assertResponse(request("test", deserializedBody(String.class)), 200, "test");
  }

  @Test
  void testTerminateNotInitialized() throws Exception {
    Assertions.assertDoesNotThrow(
        () -> LogAwareSingleton.build(() -> new JavalinRestServer(restConfig(), Set.of(), Set.of(), Set.of(), Set.of())).terminate());
  }

  @Test
  void testContentTooLarge() throws Exception {
    assertResponse(request(
        HttpRequest.newBuilder(uri("test"))
            .header("content-type", "text/plain")
            .POST(BodyPublishers.ofString("abcd".repeat(2500) + "x"))
            .build(),
        stringBody()
    ), 413, "Content Too Large");
  }

  @Test
  void testLargeContent() throws Exception {
    assertResponse(request(
        HttpRequest.newBuilder(uri("test"))
            .header("content-type", "text/plain")
            .POST(BodyPublishers.ofString("abcd".repeat(2500)))
            .build(),
        deserializedBody(String.class)
    ), 200, "10000");
  }

}
