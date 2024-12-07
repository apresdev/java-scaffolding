package dev.apres.scaffolding.rest.javalin.admin;

import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.EmptyAppConfig;
import dev.apres.scaffolding.config._EmptyAppConfig;
import dev.apres.scaffolding.rest.javalin.TestRest;

class ConfigEndpointTest extends TestRest {

  @Test
  void testGetConfig() throws Exception {
    HttpResponse<EmptyAppConfig> response = request("v1/config", deserializedBody(EmptyAppConfig.class));
    assertResponse(response, 200, _EmptyAppConfig.builder().process("test").build());
  }

  @Test
  void testGetConfigProperty() throws Exception {
    HttpResponse<String> response = request("v1/config/process", deserializedBody(String.class));
    assertResponse(response, 200, "test");
  }

  @Test
  void testUpdateConfig() throws Exception {
    HttpResponse<String> response = request(HttpRequest.newBuilder(uri("v1/config/vars.myvar"))
                                                .PUT(BodyPublishers.ofString("\"value\""))
                                                .build(), stringBody());
    assertResponse(response, 200, "");
    HttpResponse<EmptyAppConfig> updatedConfig = request("v1/config", deserializedBody(EmptyAppConfig.class));
    assertResponse(updatedConfig, 200, _EmptyAppConfig.builder().process("test").putVariable("myvar", "value").build());
  }

}
