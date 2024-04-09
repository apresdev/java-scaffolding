package dev.apres.scaffolding.rest.javalin.admin;

import com.google.common.truth.Truth;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class HealthCheckTest extends BaseTest {

  @Test
  void testHealthCheck() throws Exception {
    Javalin app = Javalin.create();
    app.addEndpoint(AdminModule.provideHealthCheckEndpoint(new HealthCheck()));
    JavalinTest.test(app, new TestConfig(false, false), (server, client) -> {
      Response response = client.get("/v1/health");
      Truth.assertThat(response.code()).isEqualTo(200);
      Truth.assertThat(response.body().string()).isEqualTo("ok");
    });
  }

}
