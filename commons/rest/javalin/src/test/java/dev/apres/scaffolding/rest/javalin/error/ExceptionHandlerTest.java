package dev.apres.scaffolding.rest.javalin.error;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;
import io.javalin.router.Endpoint;
import io.javalin.router.Endpoint.Companion.EndpointBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.rest.RestError;
import dev.apres.scaffolding.rest.RestResponse;
import dev.apres.scaffolding.rest.RestResponse.ApiStatus;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest._RestResponse;
import dev.apres.scaffolding.rest.javalin.JavalinRestException;
import dev.apres.scaffolding.rest.javalin.TestRest;
import dev.apres.scaffolding.serde.MyRecord;
import dev.apres.scaffolding.type.TypeWrapper;

class ExceptionHandlerTest extends TestRest {

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(
        new EndpointBuilder(HandlerType.GET, "/runtime-ex")
            .handler(ctx -> {
              throw new RuntimeException("runtime-ex");
            }),
        new EndpointBuilder(HandlerType.GET, "/ex")
            .handler(ctx -> {
              throw new Exception("ex");
            }),
        new EndpointBuilder(HandlerType.GET, "/invalid-arg")
            .handler(ctx -> {
              throw new InvalidArgumentException(SimpleMessage.of("invalid-arg"));
            }),
        new EndpointBuilder(HandlerType.GET, "/invalid-arg-user")
            .handler(ctx -> {
              throw new InvalidArgumentException(UserMessage.of("bad_param", "x should be lower than 100", SimpleMessage.of("invalid-arg")));
            }),
        new EndpointBuilder(HandlerType.GET, "/rest-ex")
            .handler(ctx -> {
              throw new JavalinRestException(HttpStatus.NOT_FOUND, SimpleMessage.of("error"), _RestError.builder()
                  .message("entity_not_found")
                  .description("Entity with ID x not found")
                  .path("/entities/x")
                  .build());
            }),
        new EndpointBuilder(HandlerType.GET, "/rest-user")
            .handler(ctx -> {
              throw new JavalinRestException(UserMessage.of("server_error", "connection issue"), new RuntimeException("cause"));
            }),
        new EndpointBuilder(HandlerType.GET, "/rest-errors")
            .handler(ctx -> {
              throw new JavalinRestException(HttpStatus.BAD_REQUEST, SimpleMessage.of("errors"), List.of(
                  _RestError.builder()
                      .message("bad_limit")
                      .description("Limit should be a positive number")
                      .path("limit")
                      .build(),
                  _RestError.builder()
                      .message("bad_offset")
                      .description("Offset should be a positive number")
                      .path("offset")
                      .build()
              ));
            }),
        new EndpointBuilder(HandlerType.POST, "/post").handler(ctx -> {})
    );
  }

  @ParameterizedTest
  @MethodSource("testCases")
  void testException(String path, HttpStatus status, List<RestError> errors) throws Exception {
    HttpResponse<MyRecord> response = request(path, deserializedBody(TypeWrapper.builder(RestResponse.class)
                                                                         .addParameter(TypeWrapper.of(List.class, RestError.class))
                                                                         .build()));
    assertResponse(response, status.getCode(), _RestResponse.builder()
        .status(ApiStatus.failure)
        .data(errors)
        .build());
  }

  private static Stream<Arguments> testCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("ex", HttpStatus.INTERNAL_SERVER_ERROR, List.of(_RestError.builder()
                                                                              .message("rest_error")
                                                                              .description("Unknown server error")
                                                                              .build())))
        .add(Arguments.of("runtime-ex", HttpStatus.INTERNAL_SERVER_ERROR, List.of(_RestError.builder()
                                                                                      .message("rest_error")
                                                                                      .description("Unknown server error")
                                                                                      .build())))
        .add(Arguments.of("invalid-arg", HttpStatus.BAD_REQUEST, List.of(_RestError.builder()
                                                                             .message("rest_error")
                                                                             .description("Unknown server error")
                                                                             .build())))
        .add(Arguments.of("invalid-arg-user", HttpStatus.BAD_REQUEST, List.of(_RestError.builder()
                                                                                  .message("bad_param")
                                                                                  .description("x should be lower than 100")
                                                                                  .build())))
        .add(Arguments.of("rest-ex", HttpStatus.NOT_FOUND, List.of(_RestError.builder()
                                                                       .message("entity_not_found")
                                                                       .description("Entity with ID x not found")
                                                                       .path("/entities/x")
                                                                       .build())))
        .add(Arguments.of("rest-user", HttpStatus.INTERNAL_SERVER_ERROR, List.of(_RestError.builder()
                                                                                     .message("server_error")
                                                                                     .description("connection issue")
                                                                                     .build())))
        .add(Arguments.of("rest-errors", HttpStatus.BAD_REQUEST, List.of(
            _RestError.builder()
                .message("bad_limit")
                .description("Limit should be a positive number")
                .path("limit")
                .build(),
            _RestError.builder()
                .message("bad_offset")
                .description("Offset should be a positive number")
                .path("offset")
                .build()
        )))
        .add(Arguments.of("not-found", HttpStatus.NOT_FOUND, List.of(_RestError.builder()
                                                                         .message("not_found")
                                                                         .description("GET /not-found not found")
                                                                         .build())))
        .add(Arguments.of("post", HttpStatus.NOT_FOUND, List.of(_RestError.builder()
                                                                    .message("not_found")
                                                                    .description("GET /post not found")
                                                                    .build())))
        .build();
  }

}
