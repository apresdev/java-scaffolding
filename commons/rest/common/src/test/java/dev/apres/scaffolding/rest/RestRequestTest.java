package dev.apres.scaffolding.rest;

import java.util.List;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class RestRequestTest extends BaseTest implements TestGeneratedModelObject<RestRequest> {

  @Override
  public InstanceWrapper<RestRequest> instances() {
    return new InstanceWrapper<>(
        () -> _RestRequest.builder()
            .path("/test1")
            .putParameter("q1", List.of("v1"))
            .putParameter("q2", List.of("v2", "v3"))
            .putHeader("h1", List.of("val1"))
            .putHeader("h2", List.of("val2"))
            .build(),
        _RestRequest.builder()
            .path("/test2")
            .putParameter("q1", List.of("v1"))
            .putHeader("h1", List.of("val1"))
            .build()
    );
  }

}
