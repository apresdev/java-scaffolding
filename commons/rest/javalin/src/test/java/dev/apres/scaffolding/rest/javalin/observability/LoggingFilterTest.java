package dev.apres.scaffolding.rest.javalin.observability;

import java.io.ByteArrayOutputStream;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Set;

import com.google.common.truth.Truth;
import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import io.javalin.http.HttpStatus;
import io.javalin.router.Endpoint;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;

import dev.apres.scaffolding.log.LogAwareSingleton;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.rest._RestLogConfig;
import dev.apres.scaffolding.rest.javalin.TestRest;

class LoggingFilterTest extends TestRest {

  @Mock
  private LoggingEventBuilder loggingEventBuilder;

  @BeforeEach
  void beforeEach() throws Exception {
    when(logger.atLevel(any())).thenReturn(loggingEventBuilder);
  }

  @Override
  protected Set<Endpoint> endpoints() {
    return Set.of(
        new Endpoint(HandlerType.POST, "/log", ctx -> {
          ctx.json(ctx.bodyAsClass(Object.class));
        }),
        new Endpoint(HandlerType.GET, "/log", ctx -> ctx.status(HttpStatus.OK)),
        new Endpoint(HandlerType.GET, "/error", ctx -> ctx.status(HttpStatus.INTERNAL_SERVER_ERROR))
    );
  }

  @Test
  void testLogBody() throws Exception {
    String body = """
                  { "k1": "v1", "k2": 2 }
                  """;
    HttpResponse<Object> response = request(
        HttpRequest.newBuilder(uri("log"))
            .header("content-type", "application/json")
            .POST(BodyPublishers.ofString(body))
            .build(),
        deserializedBody(Object.class)
    );
    assertResponse(response, 200, Map.of("k1", "v1", "k2", 2));
    Truth.assertThat(response.headers().firstValue("x-apres-time")).isPresent();

    verify(logger, times(2)).atLevel(Level.DEBUG);
    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("127.0.0.1"),
        eq(HandlerType.POST), eq("/log"), eq(""),
        requestHeaders(24),
        eq(body)
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.OK),
        responseHeaders("application/json"),
        eq("{\"k1\":\"v1\",\"k2\":2}")
    );
  }

  @Test
  void testLogAdmin() throws Exception {
    HttpResponse<Object> response = request(
        HttpRequest.newBuilder(uri("v1/health"))
            .GET()
            .build(),
        deserializedBody(Object.class)
    );
    assertResponse(response, 200, "ok");
    Truth.assertThat(response.headers().firstValue("x-apres-time")).isPresent();

    verify(logger, times(2)).atLevel(Level.TRACE);
    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("127.0.0.1"),
        eq(HandlerType.GET), eq("/v1/health"), eq(""),
        requestHeaders(0),
        eq("")
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.OK),
        responseHeaders("application/json"),
        eq("\"ok\"")
    );
  }

  @Test
  void testLogLargeBody() throws Exception {
    String body = """
                  { "longKeyName1": "long value1",
                    "longKeyName2": "long value2",
                    "longKeyName3": "long value3",
                    "longKeyName4": "long value4" }
                  """;
    HttpResponse<Object> response = request(
        HttpRequest.newBuilder(uri("log"))
            .header("content-type", "application/json")
            .POST(BodyPublishers.ofString(body))
            .build(),
        deserializedBody(Object.class)
    );
    assertResponse(response, 200, Map.of(
        "longKeyName1", "long value1",
        "longKeyName2", "long value2",
        "longKeyName3", "long value3",
        "longKeyName4", "long value4"
    ));
    Truth.assertThat(response.headers().firstValue("x-apres-time")).isPresent();

    verify(logger, times(2)).atLevel(Level.DEBUG);
    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("127.0.0.1"),
        eq(HandlerType.POST), eq("/log"), eq(""),
        requestHeaders(133),
        eq("""
           { "longKeyName1": "long value1",
             "longKeyName2": "long value2",
             "longKeyName3": "long value3",
            \
           """)
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.OK),
        responseHeaders("application/json"),
        eq("{\"longKeyName1\":\"long value1\",\"longKeyName2\":\"long value2\",\"longKeyName3\":\"long value3\",\"longKeyName")
    );
  }

  @Test
  void testLogGetWithQueryString() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("log?a=1&b=c&b=d"))
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "");
    Truth.assertThat(response.headers().firstValue("x-apres-time")).isPresent();

    verify(logger, times(2)).atLevel(Level.DEBUG);
    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("127.0.0.1"),
        eq(HandlerType.GET), eq("/log"), eq("?\n  a: [1]\n  b: [c, d]"),
        requestHeaders(0),
        eq("")
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.OK),
        responseHeaders("text/plain"),
        eq("")
    );
  }

  @Test
  void testLogObfuscate() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("log?password=pwd&client_secret=secret"))
            .header("authorization", "Bearer token")
            .headers("cookie", "user_data")
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 200, "");
    Truth.assertThat(response.headers().firstValue("x-apres-time")).isPresent();

    verify(logger, times(2)).atLevel(Level.DEBUG);
    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("127.0.0.1"),
        eq(HandlerType.GET), eq("/log"), eq("?\n  client_secret: ***\n  password: ***"),
        matches("""

                  Authorization: \\*\\*\\*
                  Connection: Upgrade, HTTP2-Settings
                  Content-Length: 0
                  Cookie: \\*\\*\\*
                  HTTP2-Settings: AAEAAEAAAAIAAAABAAMAAABkAAQBAAAAAAUAAEAA
                  Host: localhost:[0-9]+
                  Upgrade: h2c
                  User-Agent: Java-http-client/[0-9.]+\
                """),
        eq("")
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.OK),
        responseHeaders("text/plain"),
        eq("")
    );
  }

  @Test
  void testError() throws Exception {
    HttpResponse<String> response = request(
        HttpRequest.newBuilder(uri("error"))
            .GET()
            .build(),
        stringBody()
    );
    assertResponse(response, 500, "");
    Truth.assertThat(response.headers().firstValue("x-apres-time")).isPresent();

    verify(logger, times(2)).atLevel(Level.WARN);
    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("127.0.0.1"),
        eq(HandlerType.GET), eq("/error"), eq(""),
        requestHeaders(0),
        eq("")
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.INTERNAL_SERVER_ERROR),
        responseHeaders("text/plain"),
        eq("")
    );
  }

  @Test
  void testSkipBody() throws Exception {
    LoggingFilter filter = LogAwareSingleton.build(() -> new LoggingFilter(Set.of()));
    filter.configure(_RestLogConfig.builder()
                         .maxBodyLength(0)
                         .build());
    Context context = mock(Context.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    when(context.status()).thenReturn(HttpStatus.OK);
    when(context.path()).thenReturn("/skip");
    when(context.res()).thenReturn(response);
    filter.handle(context, 123.45f);
    verify(context, never()).attribute(LoggingFilter.REQUEST_BODY_BUFFER);
    verify(context, never()).attribute(LoggingFilter.RESPONSE_BODY_BUFFER);
  }

  @Test
  void testLogBodyBadEncoding() throws Exception {
    LoggingFilter filter = LogAwareSingleton.build(() -> new LoggingFilter(Set.of()));
    filter.configure(_RestLogConfig.builder().build());

    Context context = mock(Context.class);
    when(context.ip()).thenReturn("10.1.2.3");
    when(context.status()).thenReturn(HttpStatus.OK);
    when(context.method()).thenReturn(HandlerType.GET);
    when(context.path()).thenReturn("/bad");
    when(context.headerMap()).thenReturn(Map.of());

    ByteArrayOutputStream body = new ByteArrayOutputStream();
    body.write(new byte[] { 97, 98, 99 });
    when(context.attribute(LoggingFilter.REQUEST_BODY_BUFFER)).thenReturn(body);
    when(context.attribute(LoggingFilter.RESPONSE_BODY_BUFFER)).thenReturn(body);
    when(context.characterEncoding()).thenReturn("bad");

    HttpServletResponse response = mock(HttpServletResponse.class);
    when(context.res()).thenReturn(response);
    filter.handle(context, 123.45f);

    verify(loggingEventBuilder).log(
        requestFormat(),
        eq("10.1.2.3"),
        eq(HandlerType.GET), eq("/bad"), eq(""),
        eq(""),
        eq("abc")
    );
    verify(loggingEventBuilder).log(
        responseFormat(),
        eq(HttpStatus.OK),
        eq(""),
        eq("abc")
    );
  }

  private String requestFormat() {
    return eq("""
              Received request from {}:
              {} {}{}
              {}
              {}
              """);
  }

  private String responseFormat() {
    return eq("""
              Sending response:
              {}
              {}
              {}
              """);
  }

  private String requestHeaders(int contentlength) {
    return matches(Messages.format("""

                                     Connection: Upgrade, HTTP2-Settings
                                     Content-Length: {}{}
                                     HTTP2-Settings: AAEAAEAAAAIAAAABAAMAAABkAAQBAAAAAAUAAEAA
                                     Host: localhost:[0-9]+
                                     Upgrade: h2c
                                     User-Agent: Java-http-client/[0-9.]+\
                                   """, contentlength, contentlength == 0 ? "" : "\n  Content-Type: application/json"));
  }

  private String responseHeaders(String contentType) {
    return matches(Messages.format("""

                                     Content-Type: \\[{}]
                                     Date: \\[[a-zA-Z0-9,: ]+]
                                     traceparent: \\[00-[0-9a-f]{32}-[0-9a-f]{16}-01]
                                     x-apres-server: \\[.*]
                                     x-apres-time: \\[([0-9]+ ms, )?([0-9]+ µs, )?[0-9.]+ ns]
                                     x-apres-version: \\[1.2.3#456@2009-02-13T23:31:30.123, revision: rev]\
                                   """, contentType));
  }

}
