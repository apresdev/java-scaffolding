package dev.apres.scaffolding.rest.javalin.cors;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import com.google.common.truth.Truth;
import io.javalin.config.JavalinConfig;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;
import io.javalin.router.Endpoint;

import dev.apres.scaffolding.rest._RestCorsConfig;
import dev.apres.scaffolding.rest.javalin.TestRest;

abstract class BaseCorsHandlerTest extends TestRest {

  abstract List<String> hosts();

  @Override
  protected Set<Consumer<JavalinConfig>> configConsumers() {
    return Set.of(new CorsHandler(_RestCorsConfig.builder()
                                      .hosts(hosts())
                                      .build()));
  }

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(
        new Endpoint(HandlerType.GET, "/cors", ctx -> ctx.status(HttpStatus.OK)),
        new Endpoint(HandlerType.OPTIONS, "/cors", ctx -> ctx.status(HttpStatus.OK))
    );
  }

  void assertNoHeaders(HttpResponse<String> response) throws Exception {
    assertResponse(response, 200, "");
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Origin")).isEmpty();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Headers")).isEmpty();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Methods")).isEmpty();
  }

  void assertOrigin(HttpResponse<String> response, String origin) throws Exception {
    assertResponse(response, 200, "");
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Origin")).isPresent();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Origin")).hasValue(origin);
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Headers")).isEmpty();
    Truth.assertThat(response.headers().firstValue("Access-Control-Allow-Methods")).isEmpty();
  }

}
