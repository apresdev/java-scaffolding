package dev.apres.scaffolding.rest;

import dev.apres.scaffolding.http.HttpHeaders.HttpHeadersBuilder;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.http.HttpQueryStringParameters.HttpQueryStringParametersBuilder;
import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class RestRequestTest extends BaseTest implements TestGeneratedModelObject<RestRequest> {

  @Override
  public InstanceWrapper<RestRequest> instances() {
    return new InstanceWrapper<>(
        () -> _RestRequest.builder()
            .path("/test1")
            .parameters(new HttpQueryStringParametersBuilder()
                            .put("q1", "v1")
                            .put("q2", "v2")
                            .put("q2", "v3")
                            .queryStringParameters())
            .headers(new HttpHeadersBuilder()
                         .put("h1", "val1")
                         .put("h2", "val2")
                         .httpHeaders())
            .build(),
        _RestRequest.builder()
            .method(HttpMethod.POST)
            .path("/test2")
            .parameters(new HttpQueryStringParametersBuilder()
                            .put("q1", "v1")
                            .queryStringParameters())
            .headers(new HttpHeadersBuilder()
                         .put("h1", "val1")
                         .httpHeaders())
            .build()
    );
  }

}
