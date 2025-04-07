package dev.apres.scaffolding.rest.auth.jwt;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import com.auth0.jwk.Jwk;
import com.auth0.jwk.JwkException;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.JwkProviderBuilder;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.IncorrectClaimException;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.MissingClaimException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest._RestError;
import dev.apres.scaffolding.test.BaseTest;

class JwtVerifierTest extends BaseTest implements TestDates {

  @Mock
  private JwkProvider jwkProvider1;
  @Mock
  private JwkProvider jwkProvider2;
  @Mock
  private JwkProvider jwkProvider3;
  @Mock
  private JwkProvider jwkProvider4;
  @Mock
  private Jwk jwk;

  private JwtVerifier verifier;
  private Algorithm rsa256;

  @BeforeEach
  void beforeEach() throws Exception {
    Iterator<JwkProvider> it = List.of(jwkProvider1, jwkProvider2, jwkProvider3, jwkProvider4, jwkProvider1).iterator();
    constructionMock(JwkProviderBuilder.class, (mock, context) -> {
      when(mock.cached(anyLong(), any(Duration.class))).thenReturn(mock);
      when(mock.build()).thenReturn(it.next());
    });
    verifier = new JwtVerifier(_JwtAuthConfig.builder()
                                   .userClaim("user")
                                   .addJwt(_JwtConfig.builder()
                                               .issuer("http://test1.com")
                                               .build())
                                   .addJwt(_JwtConfig.builder()
                                               .issuer("http://test2.com")
                                               .addAudience("http://company.com")
                                               .build())
                                   .addJwt(_JwtConfig.builder()
                                               .issuer("http://test3.com")
                                               .hmac("secret")
                                               .build())
                                   .addJwt(_JwtConfig.builder()
                                               .issuer("http://test4.com")
                                               .addClaim("claim1")
                                               .addClaim("claim2")
                                               .build())
                                   .build());

    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    KeyPair keyPair = keyPairGenerator.generateKeyPair();
    rsa256 = Algorithm.RSA256(
        (RSAPublicKey) keyPair.getPublic(),
        (RSAPrivateKey) keyPair.getPrivate()
    );

    when(jwkProvider1.get("key1")).thenReturn(jwk);
    when(jwkProvider2.get("key1")).thenReturn(jwk);
    when(jwkProvider4.get("key1")).thenReturn(jwk);

    when(jwk.getAlgorithm()).thenReturn("RS256");
    when(jwk.getPublicKey()).thenReturn(keyPair.getPublic());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("algorithms")
  void testVerify(String name, PublicKey publicKey, Algorithm alg) throws Exception {
    when(jwk.getAlgorithm()).thenReturn(alg.getName());
    when(jwk.getPublicKey()).thenReturn(publicKey);
    Assertions.assertDoesNotThrow(() -> verifier.verify(JWT.create()
                                                            .withIssuer("http://test1.com")
                                                            .withKeyId("key1")
                                                            .withClaim("user", "user1")
                                                            .sign(alg)));
  }

  @Test
  void testVerifyWithAudience() throws Exception {
    Truth.assertThat(verifier.verify(JWT.create()
                                         .withIssuer("http://test2.com")
                                         .withAudience("http://company.com")
                                         .withKeyId("key1")
                                         .withClaim("user", "user1")
                                         .sign(rsa256)))
        .isNotNull();
  }

  @Test
  void testVerifyWithClaims() throws Exception {
    Truth.assertThat(verifier.verify(JWT.create()
                                         .withIssuer("http://test4.com")
                                         .withClaim("claim1", "v1")
                                         .withClaim("claim2", "v2")
                                         .withKeyId("key1")
                                         .withClaim("user", "user1")
                                         .sign(rsa256)))
        .isNotNull();
  }

  @Test
  void testVerifyHmac() throws Exception {
    Truth.assertThat(verifier.verify(JWT.create()
                                         .withIssuer("http://test3.com")
                                         .withKeyId("key1")
                                         .withClaim("user", "user1")
                                         .sign(Algorithm.HMAC256("secret"))))
        .isNotNull();
  }

  @Test
  void testUnsupportedAlg() throws Exception {
    when(jwk.getAlgorithm()).thenReturn("HMAC256");
    Assertions.assertThrows(UnsupportedBranchException.class, () -> verifier.verify(JWT.create()
                                                                                        .withIssuer("http://test1.com")
                                                                                        .withKeyId("key1")
                                                                                        .withClaim("user", "user1")
                                                                                        .sign(Algorithm.HMAC256("secret"))));
  }

  @Test
  void testVerifyJwkException() throws Exception {
    when(jwkProvider1.get("key2")).thenThrow(new JwkException("error"));
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key2")
                                                                                              .withClaim("user", "user1")
                                                                                              .sign(rsa256)));
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder()
                                                      .message("jwt-01")
                                                      .description("Error building JWT verifier")
                                                      .build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Error building JWT verifier. Errors: [RestError{message=jwt-01, description=Error building JWT verifier}]");
  }

  @Test
  void testBadJwkUrl() throws Exception {
    Assertions.assertThrows(ConfigurationException.class, () -> new JwtVerifier(_JwtAuthConfig.builder()
                                                                                    .userClaim("user")
                                                                                    .addJwt(_JwtConfig.builder()
                                                                                                .issuer("bad url")
                                                                                                .build())
                                                                                    .build()));
  }

  @Test
  void testVerifyExpiredToken() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .withExpiresAt(Instant.now().minusSeconds(10))
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(TokenExpiredException.class);
  }

  @Test
  void testVerifyWithBadAudience() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test2.com")
                                                                                              .withAudience("http://bad.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(IncorrectClaimException.class);
  }

  @Test
  void testVerifyWithBadAlgorithm() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .sign(Algorithm.HMAC256("secret"))));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(AlgorithmMismatchException.class);
  }

  @Test
  void testVerifyWithBadKey() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .sign((Algorithm) rsa(Algorithm::RSA256).get()[2])));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(SignatureVerificationException.class);
  }

  @Test
  void testVerifyWithMissingUserClaim() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(MissingClaimException.class);
  }

  @Test
  void testVerifyWithMissingClaim() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test4.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .withClaim("claim1", "v1")
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(MissingClaimException.class);
  }

  @Test
  void testVerifyBadToken() throws Exception {
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify("token"));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(JWTDecodeException.class);
  }

  @Test
  void testWithTenantClaim() throws Exception {
    verifier = new JwtVerifier(_JwtAuthConfig.builder()
                                   .userClaim("user")
                                   .tenantClaim("tenant")
                                   .addJwt(_JwtConfig.builder()
                                               .issuer("http://test1.com")
                                               .build())
                                   .build());
    Truth.assertThat(verifier.verify(JWT.create()
                                         .withIssuer("http://test1.com")
                                         .withKeyId("key1")
                                         .withClaim("user", "user1")
                                         .withClaim("tenant", "tenant1")
                                         .sign(rsa256)))
        .isNotNull();
  }

  @Test
  void testWithMissingTenantClaim() throws Exception {
    verifier = new JwtVerifier(_JwtAuthConfig.builder()
                                   .userClaim("user")
                                   .tenantClaim("tenant")
                                   .addJwt(_JwtConfig.builder()
                                               .issuer("http://test1.com")
                                               .build())
                                   .build());
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(MissingClaimException.class);
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("claimValueType")
  void testWithClaimValue(
      String name,
      UnaryOperator<_JwtConfig.Builder> cfgValue,
      UnaryOperator<JWTCreator.Builder> jwtValue
  ) throws Exception {
    _JwtConfig.Builder jwtCfg = _JwtConfig.builder()
        .issuer("http://test1.com");
    jwtCfg = cfgValue.apply(jwtCfg);
    verifier = new JwtVerifier(_JwtAuthConfig.builder()
                                   .userClaim("user")
                                   .addJwt(jwtCfg.build())
                                   .build());
    JWTCreator.Builder jwt = JWT.create()
        .withIssuer("http://test1.com")
        .withKeyId("key1")
        .withClaim("user", "user1");
    jwt = jwtValue.apply(jwt);
    Truth.assertThat(verifier.verify(jwt.sign(rsa256)))
        .isNotNull();
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("claimValueType")
  void testWithMissingClaimValue(
      String name,
      UnaryOperator<_JwtConfig.Builder> cfgValue,
      UnaryOperator<JWTCreator.Builder> jwtValue
  ) throws Exception {
    _JwtConfig.Builder jwtCfg = _JwtConfig.builder()
        .issuer("http://test1.com");
    jwtCfg = cfgValue.apply(jwtCfg);
    verifier = new JwtVerifier(_JwtAuthConfig.builder()
                                   .userClaim("user")
                                   .addJwt(jwtCfg.build())
                                   .build());
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(MissingClaimException.class);
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("claimValueType")
  void testWithBadClaimValue(
      String name,
      UnaryOperator<_JwtConfig.Builder> cfgValue,
      UnaryOperator<JWTCreator.Builder> jwtValue
  ) throws Exception {
    _JwtConfig.Builder jwtCfg = _JwtConfig.builder()
        .issuer("http://test1.com");
    jwtCfg = cfgValue.apply(jwtCfg);
    verifier = new JwtVerifier(_JwtAuthConfig.builder()
                                   .userClaim("user")
                                   .addJwt(jwtCfg.build())
                                   .build());
    RestException ex = Assertions.assertThrows(RestException.class, () -> verifier.verify(JWT.create()
                                                                                              .withIssuer("http://test1.com")
                                                                                              .withKeyId("key1")
                                                                                              .withClaim("user", "user1")
                                                                                              .withClaim(name, "bad")
                                                                                              .sign(rsa256)));
    assertJwtError(ex);
    Truth.assertThat(ex)
        .hasCauseThat()
        .isInstanceOf(IncorrectClaimException.class);
  }

  private void assertJwtError(RestException ex) {
    Truth.assertThat(ex.status()).isEqualTo(RestStatus.UNAUTHORIZED);
    Truth.assertThat(ex.errors()).containsExactly(_RestError.builder()
                                                      .message("jwt-02")
                                                      .description("Invalid JWT token")
                                                      .build());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Invalid JWT token. Errors: [RestError{message=jwt-02, description=Invalid JWT token}]");
  }

  private static Stream<Arguments> algorithms() throws Exception {
    return Stream.<Arguments>builder()
        .add(rsa(Algorithm::RSA256))
        .add(rsa(Algorithm::RSA384))
        .add(rsa(Algorithm::RSA512))
        .add(ecdsa(Algorithm::ECDSA256))
        .add(ecdsa(Algorithm::ECDSA384))
        .add(ecdsa(Algorithm::ECDSA512))
        .build();
  }

  private static Arguments rsa(BiFunction<RSAPublicKey, RSAPrivateKey, Algorithm> builder) throws Exception {
    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    KeyPair keyPair = keyPairGenerator.generateKeyPair();
    Algorithm alg = builder.apply((RSAPublicKey) keyPair.getPublic(), (RSAPrivateKey) keyPair.getPrivate());
    return Arguments.of(alg.getName(), keyPair.getPublic(), alg);
  }

  private static Arguments ecdsa(BiFunction<ECPublicKey, ECPrivateKey, Algorithm> builder) throws Exception {
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
    keyGen.initialize(new ECGenParameterSpec("secp256r1"), new SecureRandom());
    KeyPair keyPair = keyGen.generateKeyPair();
    Algorithm alg = builder.apply((ECPublicKey) keyPair.getPublic(), (ECPrivateKey) keyPair.getPrivate());
    return Arguments.of(alg.getName(), keyPair.getPublic(), alg);
  }

  private static Stream<Arguments> claimValueType() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(
            "str",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("str", "val"),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("str", "val")
        ))
        .add(Arguments.of(
            "bool",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("bool", true),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("bool", true)
        ))
        .add(Arguments.of(
            "int",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("int", 1),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("int", 1)
        ))
        .add(Arguments.of(
            "lng",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("lng", 2L),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("lng", 2L)
        ))
        .add(Arguments.of(
            "dbl",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("dbl", 3.4),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("dbl", 3.4)
        ))
        .add(Arguments.of(
            "dte",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("dte", MOCK_ZDT),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("dte", MOCK_ZDT.toInstant())
        ))
        .add(Arguments.of(
            "other",
            (UnaryOperator<_JwtConfig.Builder>) cfg -> cfg.putClaimValue("other", 1.2f),
            (UnaryOperator<JWTCreator.Builder>) jwt -> jwt.withClaim("other", "1.2")
        ))
        .build();
  }

}
