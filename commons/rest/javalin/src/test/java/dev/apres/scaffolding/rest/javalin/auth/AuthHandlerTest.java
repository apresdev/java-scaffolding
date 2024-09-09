package dev.apres.scaffolding.rest.javalin.auth;

import java.util.List;
import java.util.Map;

import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.config.common.ToggleConfig.State;
import dev.apres.scaffolding.http.HttpHeaders;
import dev.apres.scaffolding.http.HttpQueryStringParameters.HttpQueryStringParametersBuilder;
import dev.apres.scaffolding.rest.RestRequest;
import dev.apres.scaffolding.rest._PathBasedConfig;
import dev.apres.scaffolding.rest._RestRequest;
import dev.apres.scaffolding.rest.auth.AuthenticationHandler;
import dev.apres.scaffolding.rest.auth.AuthorizationHandler;
import dev.apres.scaffolding.rest.auth._AuthConfig;
import dev.apres.scaffolding.test.BaseTest;

class AuthHandlerTest extends BaseTest {

  @Mock
  private AuthenticationHandler authn;
  @Mock
  private AuthorizationHandler authz;
  @Mock
  private Context context;

  private AuthHandler handler;

  @BeforeEach
  void beforeEach() throws Exception {
    handler = new AuthHandler(authn, authz);
    handler.configure(_AuthConfig.builder()
                          .addAuthentication(_PathBasedConfig.builder()
                                                 .path("/test")
                                                 .state(State.OFF)
                                                 .build())
                          .addAuthentication(_PathBasedConfig.builder()
                                                 .path("/.*")
                                                 .state(State.ON)
                                                 .build())
                          .addAuthorization(_PathBasedConfig.builder()
                                                .path("/test")
                                                .state(State.OFF)
                                                .build())
                          .addAuthorization(_PathBasedConfig.builder()
                                                .path("/skip")
                                                .state(State.OFF)
                                                .build())
                          .addAuthorization(_PathBasedConfig.builder()
                                                .path("/.*")
                                                .state(State.ON)
                                                .build())
                          .build());
  }

  @Test
  void testHandle() throws Exception {
    when(context.method()).thenReturn(HandlerType.GET);
    when(context.path()).thenReturn("/any");
    when(context.queryParamMap()).thenReturn(Map.of("q1", List.of("v1"), "q2", List.of("1", "2")));
    when(context.headerMap()).thenReturn(Map.of("h1", "v1", "h2", "v2"));
    handler.handle(context);
    RestRequest request = _RestRequest.builder()
        .path("/any")
        .parameters(new HttpQueryStringParametersBuilder()
                        .put("q1", "v1")
                        .put("q2", "1")
                        .put("q2", "2")
                        .queryStringParameters())
        .headers(new HttpHeaders.HttpHeadersBuilder()
                     .put("h1", "v1")
                     .put("h2", "v2")
                     .httpHeaders())
        .build();
    verify(authn).authenticate(request);
    verify(authz).authorize(request);
  }

  @Test
  void testHandleSkipBoth() throws Exception {
    when(context.method()).thenReturn(HandlerType.GET);
    when(context.path()).thenReturn("/test");
    handler.handle(context);
    verifyNoInteractions(authn);
    verifyNoInteractions(authz);
  }

  @Test
  void testHandleSkipAuthz() throws Exception {
    when(context.method()).thenReturn(HandlerType.GET);
    when(context.path()).thenReturn("/skip");
    handler.handle(context);
    RestRequest request = _RestRequest.builder().path("/skip").build();
    verify(authn).authenticate(request);
    verifyNoInteractions(authz);
  }

  @Test
  void testHandleSkipOptions() throws Exception {
    when(context.method()).thenReturn(HandlerType.OPTIONS);
    when(context.path()).thenReturn("/any");
    handler.handle(context);
    verifyNoInteractions(authn);
    verifyNoInteractions(authz);
  }

  @Test
  void testHandleUpdatedConfig() throws Exception {
    handler.onEvent(new ConfigChangedEvent(_AuthConfig.builder()
                                               .addAuthentication(_PathBasedConfig.builder()
                                                                      .path("/.*")
                                                                      .state(State.OFF)
                                                                      .build())
                                               .addAuthorization(_PathBasedConfig.builder()
                                                                     .path("/.*")
                                                                     .state(State.OFF)
                                                                     .build())
                                               .build(), List.of("authn", "authz")));
    when(context.path()).thenReturn("/any");
    handler.handle(context);
    verifyNoInteractions(authn);
    verifyNoInteractions(authz);
  }

}
