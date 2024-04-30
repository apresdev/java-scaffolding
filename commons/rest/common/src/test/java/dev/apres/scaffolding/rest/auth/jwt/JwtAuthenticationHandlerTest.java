package dev.apres.scaffolding.rest.auth.jwt;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.http.HttpHeaders.HttpHeadersBuilder;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.rest._RestRequest;
import dev.apres.scaffolding.test.BaseTest;

class JwtAuthenticationHandlerTest extends BaseTest {

  private MockedConstruction<JwtVerifier> verifier;
  private JwtAuthConfig config;
  private JwtAuthenticationHandler handler;

  @BeforeEach
  void beforeEach() throws Exception {
    handler = new JwtAuthenticationHandler();
    config = _JwtAuthConfig.builder()
        .addJwt(_JwtConfig.builder()
                    .issuer("http://test1.com")
                    .build())
        .addJwt(_JwtConfig.builder()
                    .issuer("http://test2.com")
                    .addAudience("http://company.com")
                    .build())
        .build();

    verifier = constructionMock(JwtVerifier.class, (mock, context) -> {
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
        .isEqualTo("Missing authorization header");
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
        .isEqualTo("Missing scheme in authorization header");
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
        .isEqualTo("Invalid scheme in authorization header: 'basic'");
  }

  @Test
  void testOnConfigChange() throws Exception {
    config = _JwtAuthConfig.builder()
        .addJwt(_JwtConfig.builder()
                    .issuer("http://test1.com")
                    .build())
        .build();
    handler.onEvent(new ConfigChangedEvent(config, List.of("jwts")));
    Truth.assertThat(verifier.constructed()).hasSize(2);
  }

}
