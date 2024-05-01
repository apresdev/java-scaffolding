package dev.apres.scaffolding.http;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import dev.apres.scaffolding.util.Loop;

/* default */ class HttpMultiValueMapDeserializer<V extends HttpMultiValueMap> extends JsonDeserializer<V> {

  private final Function<Map<String, List<String>>, V> builder;

  /* default */ HttpMultiValueMapDeserializer(Function<Map<String, List<String>>, V> builder) {
    super();
    this.builder = builder;
  }

  @Override
  @SuppressWarnings("unchecked")
  public V deserialize(JsonParser parser, DeserializationContext context) throws IOException {
    Map<String, ?> headers = parser.readValueAs(Map.class);
    return builder.apply(Loop.map(headers, this::values));
  }

  private List<String> values(Object value) {
    if (value instanceof Iterable<?> iterable) {
      return Loop.map(iterable, String::valueOf);
    }
    return List.of(String.valueOf(value));
  }

  /* default */ static class HttpHeadersDeserializer extends HttpMultiValueMapDeserializer<HttpHeaders> {

    /* default */ HttpHeadersDeserializer() {
      super(HttpHeaders::new);
    }

  }

  /* default */ static class HttpQueryStringParametersDeserializer extends HttpMultiValueMapDeserializer<HttpQueryStringParameters> {

    /* default */ HttpQueryStringParametersDeserializer() {
      super(HttpQueryStringParameters::new);
    }

  }

}
