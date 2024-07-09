package dev.apres.scaffolding.rest.javalin;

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
    return Set.of(new EndpointBuilder(HandlerType.GET, "/test")
                      .handler(ctx -> ctx.json("test")));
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

}
