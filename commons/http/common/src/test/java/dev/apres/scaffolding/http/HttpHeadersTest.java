package dev.apres.scaffolding.http;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.http.HttpHeaders.HttpHeadersBuilder;

class HttpHeadersTest extends HttpMultiValueMapTest<HttpHeaders> {

  @Override
  public InstanceWrapper<HttpHeaders> instances() {
    return new InstanceWrapper<>(
        () -> new HttpHeadersBuilder()
            .put("k1", "v1")
            .put("k2", "v2")
            .put("k2", "v3")
            .httpHeaders(),
        new HttpHeadersBuilder()
            .set("k1", List.of("v1", "v2"))
            .httpHeaders(),
        new HttpHeadersBuilder()
            .put(Map.of("k1", "v1", "k2", "v2"))
            .httpHeaders(),
        new HttpHeadersBuilder()
            .set(Map.of("k1", List.of("v1", "v2"), "k2", List.of("v3")))
            .httpHeaders()
    );
  }

  @Test
  void testCaseInsensitive() throws Exception {
    Truth.assertThat(instances().instance1().first("K1")).hasValue("v1");
  }

}
