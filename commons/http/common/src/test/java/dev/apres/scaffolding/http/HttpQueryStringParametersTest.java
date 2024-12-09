package dev.apres.scaffolding.http;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.http.HttpQueryStringParameters.HttpQueryStringParametersBuilder;

class HttpQueryStringParametersTest extends HttpMultiValueMapTest<HttpQueryStringParameters> {

  @Override
  public InstanceWrapper<HttpQueryStringParameters> instances() {
    return new InstanceWrapper<>(
        () -> new HttpQueryStringParametersBuilder()
            .put("k1", "v1")
            .put("k2", "v2")
            .put("k2", "v3")
            .queryStringParameters(),
        new HttpQueryStringParametersBuilder()
            .set("k1", List.of("v1", "v2"))
            .queryStringParameters(),
        new HttpQueryStringParametersBuilder()
            .put(Map.of("k1", "v1", "k2", "v2"))
            .queryStringParameters(),
        new HttpQueryStringParametersBuilder()
            .set(Map.of("k1", List.of("v1", "v2"), "k2", List.of("v3")))
            .queryStringParameters()
    );
  }

  @Test
  void testCaseSensitive() throws Exception {
    Truth.assertThat(instances().instance1().first("K1")).isEmpty();
  }

}
