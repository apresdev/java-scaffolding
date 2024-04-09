package dev.apres.scaffolding.rest.javalin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodySubscriber;
import java.net.http.HttpResponse.BodySubscribers;
import java.util.Set;

import com.google.common.truth.Truth;
import io.javalin.Javalin;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint.Companion.EndpointBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.lifecycle.Terminator.Priority;
import dev.apres.scaffolding.rest._RestConfig;
import dev.apres.scaffolding.test.BaseTest;

class JavalinRestServerTest extends BaseTest {

  @Mock
  private Terminator terminator;
  private JavalinRestServer server;

  @BeforeEach
  void beforeEach() throws Exception {
    server = new JavalinRestServer(
        _RestConfig.builder().port(0).build(),
        Set.of(cfg -> {}),
        Set.of(
            new EndpointBuilder(HandlerType.GET, "/test")
                .handler(ctx -> ctx.json("test"))
        )
    );
  }

  @AfterEach
  void afterEach() throws Exception {
    server.terminate();
  }

  @Test
  void testInit() throws Exception {
    server.init();
    Javalin app = getField(server, Javalin.class);
    BodySubscriber<String> body = BodySubscribers.ofString(Defaults.DEFAULT_CHARSET);
    HttpClient.newHttpClient().send(
        HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + app.port() + "/test"))
            .build(),
        res -> {
          Truth.assertThat(res.statusCode()).isEqualTo(200);
          return body;
        }
    );
    body.getBody().thenAccept(content -> Truth.assertThat(content).isEqualTo("test"));
  }

  @Test
  void testRegister() throws Exception {
    server.register(terminator);
    verify(terminator).register(server, Priority.HIGH);
  }

}
