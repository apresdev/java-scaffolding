package dev.apres.scaffolding.rest.auth.jwt;

import java.util.List;
import java.util.Set;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.http.HttpHeaders.HttpHeadersBuilder;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest._RestRequest;
import dev.apres.scaffolding.test.BaseTest;

class JwtAuthenticationHandlerTest extends BaseTest {

  @Mock
  JwtProcessor jwtProcessor;
  private MockedConstruction<JwtVerifier> verifier;
  private JwtAuthConfig config;
  private JwtAuthenticationHandler handler;

  @BeforeEach
  void beforeEach() throws Exception {
    doReturn(0).when(jwtProcessor).order();

    handler = new JwtAuthenticationHandler(Set.of(jwtProcessor));
    config = _JwtAuthConfig.builder()
        .userClaim("user")
        .tenantClaim("tenant")
        .addJwt(_JwtConfig.builder()
                    .issuer("http://test1.com")
                    .build())
        .addJwt(_JwtConfig.builder()
                    .issuer("http://test2.com")
                    .addAudience("http://company.com")
                    .build())
        .build();

    verifier = constructionMock(JwtVerifier.class, (mock, context) -> {
      when(mock.verify(anyString())).thenReturn(JWT.decode(JWT.create()
                                                               .withClaim("user", "user1")
                                                               .withClaim("tenant", "tenant1")
                                                               .sign(Algorithm.HMAC256("secret"))));
      Truth.assertThat(context.arguments().get(0)).isEqualTo(config);
    });
    handler.configure(config);
  }

  @Test
  void testAuthenticate() throws Exception {
    handler.authenticate(_RestRequest.builder()
                             .path("/test")
                             .headers(new HttpHeadersBuilder()
                                          .put("authorization", "Bearer token")
                                          .httpHeaders())
                             .build());
    verify(verifier.constructed().get(0)).verify("token");
    Truth.assertThat(AuthContext.get().user()).hasValue("user1");
    Truth.assertThat(AuthContext.get().tenant()).hasValue("tenant1");
    Truth.assertThat(AuthContext.get().scheme()).hasValue("Bearer");
    Truth.assertThat(AuthContext.get().token()).hasValue("token");

    verify(jwtProcessor, times(1)).process(any());
  }

  @Test
  void testAuthenticateNoHeader() throws Exception {
    RestException ex = Assertions.assertThrows(
        RestException.class,
        () -> handler.authenticate(_RestRequest.builder()
                                       .path("/test")
                                       .build())
    );
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder()
                                                      .message("auth-01")
                                                      .description("Unauthorized")
                                                      .build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Missing authorization header. Errors: [RestError{message=auth-01, description=Unauthorized}]");
  }

  @Test
  void testAuthenticateBadHeader() throws Exception {
    RestException ex = Assertions.assertThrows(
        RestException.class,
        () -> handler.authenticate(_RestRequest.builder()
                                       .path("/test")
                                       .headers(new HttpHeadersBuilder()
                                                    .put("authorization", "token")
                                                    .httpHeaders())
                                       .build())
    );
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder()
                                                      .message("auth-02")
                                                      .description("Unauthorized")
                                                      .build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Missing scheme in authorization header. Errors: [RestError{message=auth-02, description=Unauthorized}]");
  }

  @Test
  void testAuthenticateBadScheme() throws Exception {
    RestException ex = Assertions.assertThrows(
        RestException.class,
        () -> handler.authenticate(_RestRequest.builder()
                                       .path("/test")
                                       .headers(new HttpHeadersBuilder()
                                                    .put("authorization", "basic user:pwd")
                                                    .httpHeaders())
                                       .build())
    );
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder()
                                                      .message("auth-03")
                                                      .description("Unauthorized")
                                                      .build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Invalid scheme in authorization header: 'basic'. Errors: [RestError{message=auth-03, description=Unauthorized}]");
  }

  @Test
  void testOnConfigChange() throws Exception {
    config = _JwtAuthConfig.builder()
        .userClaim("user")
        .addJwt(_JwtConfig.builder()
                    .issuer("http://test1.com")
                    .build())
        .build();
    handler.onEvent(new ConfigChangedEvent(config, List.of("jwts")));
    Truth.assertThat(verifier.constructed()).hasSize(2);

    handler.authenticate(_RestRequest.builder()
                             .path("/test")
                             .headers(new HttpHeadersBuilder()
                                          .put("authorization", "Bearer token")
                                          .httpHeaders())
                             .build());
    Truth.assertThat(AuthContext.get().user()).hasValue("user1");
    Truth.assertThat(AuthContext.get().tenant()).isEmpty();
    Truth.assertThat(AuthContext.get().scheme()).hasValue("Bearer");
    Truth.assertThat(AuthContext.get().token()).hasValue("token");
  }

}
