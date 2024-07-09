package dev.apres.scaffolding.rest.javalin.observability;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.context.ContextData;
import dev.apres.scaffolding.rest.javalin.OrderedHandler;
import dev.apres.scaffolding.rest.javalin.TestRest;

class ContextFilterTest extends TestRest {

  private ContextData contextData;

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(new Endpoint(HandlerType.GET, "/ctx", ctx -> ctx.json(Context.get().get("test"))));
  }

  @Override
  protected Set<OrderedHandler> handlers() {
    return Set.of(new OrderedHandler(
        new Endpoint(HandlerType.BEFORE_MATCHED, "/*", ctx -> {
          contextData = Context.get();
          contextData.set("test", "value");
        }),
        0
    ));
  }

  @Test
  void testContext() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("ctx"))
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "\"value\"");
    Truth.assertThat((Object) contextData.get("test")).isNull();
  }

}
