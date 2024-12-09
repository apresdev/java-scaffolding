package dev.apres.scaffolding.http;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import dev.apres.scaffolding.http.HttpMultiValueMapDeserializer.HttpHeadersDeserializer;

@JsonDeserialize(using = HttpHeadersDeserializer.class)
public record HttpHeaders(@Nonnull @JsonValue Map<String, List<String>> values) implements HttpMultiValueMap {

  public static final HttpHeaders EMPTY = new HttpHeaders(Map.of());

  public HttpHeaders(Map<String, List<String>> values) {
    this.values = values;
  }

  public static class HttpHeadersBuilder extends HttpMultiValueMapBuilder<HttpHeadersBuilder> {

    public HttpHeaders httpHeaders() {
      return new HttpHeaders(build(false));
    }

  }

}
