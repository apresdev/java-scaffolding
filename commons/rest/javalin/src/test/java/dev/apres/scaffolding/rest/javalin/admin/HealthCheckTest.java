package dev.apres.scaffolding.rest.javalin.admin;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.javalin.TestRest;

class HealthCheckTest extends TestRest {

  @Test
  void testHealthCheck() throws Exception {
    assertResponse(request("v1/health", deserializedBody(String.class)), 200, "ok");
  }

}
