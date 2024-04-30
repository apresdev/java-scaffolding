package dev.apres.scaffolding.http;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import dev.apres.scaffolding.http.HttpMultiValueMapDeserializer.HttpQueryStringParametersDeserializer;

@JsonDeserialize(using = HttpQueryStringParametersDeserializer.class)
public record HttpQueryStringParameters(@Nonnull @JsonValue Map<String, List<String>> values) implements HttpMultiValueMap {

  public static final HttpQueryStringParameters EMPTY = new HttpQueryStringParameters(Map.of());

  public HttpQueryStringParameters(Map<String, List<String>> values) {
    this.values = values;
  }

  public static class HttpQueryStringParametersBuilder extends HttpMultiValueMapBuilder<HttpQueryStringParametersBuilder> {

    public HttpQueryStringParameters queryStringParameters() {
      return new HttpQueryStringParameters(build(true));
    }

  }

}
