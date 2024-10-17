package dev.apres.scaffolding.rest.javalin;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodySubscribers;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import io.javalin.http.HttpStatus;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.rest.RestError;
import dev.apres.scaffolding.rest.RestResponse;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.type.TypeWrapper;
import dev.apres.scaffolding.type.comparator.Context;
import dev.apres.scaffolding.type.comparator.Context.Option;

public interface TestHttp {

  Context COMPARISON_CONTENT = new Context(EnumFlags.of(Option.COLLECT_ERRORS, Option.IN_ORDER));

  int port();

  @Nonnull
  String token();

  @Nonnull
  Serde json();

  @Nonnull
  Map<String, Object> ids();

  @Nonnull
  default BodyPublisher body(@Nonnull final Object body) {
    return BodyPublishers.ofString(
        json()
            .serialize(
                body,
                SerializationContext.of().withIncludeEmpty(true)
            )
            .asString()
    );
  }

  @Nonnull
  default HttpResponse<InputStream> get(@Nonnull final String path) throws IOException, InterruptedException {
    return request(path, builder -> builder);
  }

  @Nonnull
  default HttpResponse<InputStream> delete(@Nonnull final String path) throws IOException, InterruptedException {
    return request(path, Builder::DELETE);
  }

  @Nonnull
  default HttpResponse<InputStream> post(@Nonnull final String path, @Nonnull final Object body) throws IOException, InterruptedException {
    return post(path, body(body));
  }

  @Nonnull
  default HttpResponse<InputStream> post(@Nonnull final String path, @Nonnull final BodyPublisher body) throws IOException, InterruptedException {
    return request(path, builder -> builder.POST(body));
  }

  @Nonnull
  default HttpResponse<InputStream> put(@Nonnull final String path, @Nonnull final Object body) throws IOException, InterruptedException {
    return put(path, body(body));
  }

  @Nonnull
  default HttpResponse<InputStream> put(@Nonnull final String path, @Nonnull final BodyPublisher body) throws IOException, InterruptedException {
    return request(path, builder -> builder.PUT(body));
  }

  @Nonnull
  default HttpResponse<InputStream> request(@Nonnull final String path, @Nonnull final UnaryOperator<Builder> builder)
      throws IOException, InterruptedException {
    return HttpClient.newHttpClient().send(
        builder.apply(HttpRequest.newBuilder()
                          .uri(URI.create("http://localhost:" + port() + path))
                          .header("authorization", "Bearer " + token()))
            .build(),
        res -> BodySubscribers.ofInputStream()
    );
  }

  @Nonnull
  default <T> RestResponse<T> read(@Nonnull final HttpResponse<InputStream> response, @Nonnull final TypeWrapper type) {
    return read(response, type, 200);
  }

  @Nonnull
  default <T> RestResponse<T> read(
      @Nonnull final HttpResponse<InputStream> response,
      @Nonnull final TypeWrapper type,
      final int expectedStatus
  ) {
    Truth.assertThat(response.statusCode()).isEqualTo(expectedStatus);
    final RestResponse<T> data = json().deserialize(
        new StreamSerializedInput(IoSuppliers.from(response.body())),
        TypeWrapper.builder(RestResponse.class)
            .addParameter(type)
            .build()
    );
    Truth.assertThat(data.status()).isEqualTo(ApiStatus.success);
    return data;
  }

  /**
   * Asserts that an HTTP response returns a {@link RestError}.
   *
   * @param response The HTTP response.
   * @param expectedStatus The expected HTTP response status.
   * @return The actual HTTP response
   */
  @Nonnull
  default RestResponse<List<RestError>> assertErrorResponse(@Nonnull final HttpResponse<InputStream> response, final HttpStatus expectedStatus) {
    return assertErrorResponse(response, expectedStatus.getCode());
  }

  /**
   * Asserts that an HTTP response returns a {@link RestError}.
   *
   * @param response The HTTP response.
   * @param expectedStatusCode The expected HTTP response status code.
   * @return The actual HTTP response
   */
  @Nonnull
  default RestResponse<List<RestError>> assertErrorResponse(@Nonnull final HttpResponse<InputStream> response, final int expectedStatusCode) {

    Truth.assertThat(response.statusCode()).isEqualTo(expectedStatusCode);

    final RestResponse<List<RestError>> data = json().deserialize(
        new StreamSerializedInput(IoSuppliers.from(response.body())),
        TypeWrapper.builder(RestResponse.class)
            .addParameter(TypeWrapper.of(List.class, RestError.class))
            .build()
    );

    Truth.assertThat(data.status()).isEqualTo(ApiStatus.failure);

    return data;
  }

  /**
   * Asserts that an HTTP response returns a "404 Not Found" with the appropriate {@link RestError}.
   *
   * @param response The HTTP response.
   * @return The actual HTTP response
   */
  @Nonnull
  default RestResponse<List<RestError>> assertNotFound(@Nonnull final HttpResponse<InputStream> response) {
    return assertErrorResponse(response, HttpStatus.NOT_FOUND);
  }

}
