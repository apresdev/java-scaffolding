package dev.apres.scaffolding.rest.javalin.serde;

import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.javalin.router.Endpoint;
import io.javalin.router.Endpoint.Companion.EndpointBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.rest.RestError;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestResponse;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.type.TypeWrapper;

class SerdeJsonMapperTest extends TestRest {

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(
        new EndpointBuilder(HandlerType.POST, "/bodyAsClass")
            .handler(ctx -> ctx.json(ctx.bodyAsClass(MyRecord.class))),
        new EndpointBuilder(HandlerType.POST, "/bodyStreamAsClass")
            .handler(ctx -> ctx.json(ctx.bodyStreamAsClass(MyRecord.class))),
        new EndpointBuilder(HandlerType.POST, "/bodyAsClassJsonStream")
            .handler(ctx -> ctx.jsonStream(ctx.bodyAsClass(MyRecord.class))),
        new EndpointBuilder(HandlerType.POST, "/bodyAsClassWriteJsonStream")
            .handler(ctx -> ctx.writeJsonStream(Stream.of(ctx.bodyAsClass(MyRecord.class))))
    );
  }

  @ParameterizedTest
  @ValueSource(strings = { "bodyAsClass", "bodyStreamAsClass", "bodyAsClassJsonStream" })
  void testPost(String path) throws Exception {
    HttpResponse<MyRecord> response = request(request(path), deserializedBody(MyRecord.class));
    assertResponse(response, 200, new MyRecord("value", 123));
  }

  @Test
  void testWriteStream() throws Exception {
    HttpResponse<MyRecord> response = request(request("bodyAsClassWriteJsonStream"), deserializedBody(TypeWrapper.of(List.class, MyRecord.class)));
    assertResponse(response, 200, List.of(new MyRecord("value", 123)));
  }

  @Test
  void testPostBadBody() throws Exception {
    HttpResponse<RestResponse> response = request(
        HttpRequest.newBuilder(uri("bodyAsClass"))
            .POST(BodyPublishers.ofString("""
                                          { "a": "value", "b": 123, "c": "unknown" }
                                          """))
            .build(),
        deserializedBody(TypeWrapper.builder(RestResponse.class).addParameter(TypeWrapper.of(List.class, RestError.class)).build())
    );
    assertResponse(response, 400, _RestResponse.builder()
        .status(ApiStatus.failure)
        .data(List.of(
            _RestError.builder()
                .message("serde_001")
                .description(
                    "Unrecognized field \"c\" (class dev.apres.scaffolding.rest.javalin.serde.SerdeJsonMapperTest$MyRecord), not marked as ignorable")
                .build()
        ))
        .build());
  }

  @Test
  void testPostInvalidBody() throws Exception {
    Serde serde = mock(Serde.class);
    SerdeJsonMapper mapper = new SerdeJsonMapper(serde);
    when(serde.deserialize(any(), eq(TypeWrapper.of(Object.class))))
        .thenThrow(new SerdeException("error"));
    RestException ex = Assertions.assertThrows(RestException.class, () -> mapper.fromJsonString("bad JSON", Object.class));
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder()
                                                      .message("bad_request_body")
                                                      .description("Error reading request body")
                                                      .build());
  }

  private HttpRequest request(String path) throws Exception {
    return HttpRequest.newBuilder(uri(path))
        .POST(BodyPublishers.ofString("""
                                      { "a": "value", "b": 123 }
                                      """))
        .build();
  }

  private record MyRecord(String a, int b) {}

}
