package dev.apres.scaffolding.rest.auth.jwt;

import java.net.MalformedURLException;
import java.net.URI;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

import com.auth0.jwk.InvalidPublicKeyException;
import com.auth0.jwk.Jwk;
import com.auth0.jwk.JwkException;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.JwkProviderBuilder;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.auth0.jwt.interfaces.Verification;

import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.config.common.CacheConfig;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.unit.DurationUnit;
import dev.apres.scaffolding.unit.UnitQuantity;

/* default */ class JwtVerifier {

  private static final String[] EMPTY_STRING_ARRAY = new String[0];
  private static final String JWK_ERROR = "jwt-01";
  private static final String JWT_ERROR = "jwt-02";

  private final Registry<String, JwkWrapper> jwkProviders = new ConcurrentRegistry<>("JWK providers");
  private final JwtAuthConfig authConfig;

  /* default */ JwtVerifier(JwtAuthConfig authConfig) {
    super();
    this.authConfig = authConfig;
    for (JwtConfig jwt : authConfig.jwts()) {
      jwkProviders.register(jwt.issuer(), new JwkWrapper(jwt, jwkProvider(jwt)));
    }
  }

  /* default */ DecodedJWT verify(String token) {
    try {
      DecodedJWT jwt = JWT.decode(token);
      JWTVerifier jwtVerifier = jwtVerifier(jwt);
      jwtVerifier.verify(jwt);
      return jwt;
    } catch (JWTVerificationException e) {
      throw new RestException(RestStatus.UNAUTHORIZED, UserMessage.of(JWT_ERROR, "Invalid JWT token"), e);
    }
  }

  private Algorithm algorithm(Jwk jwk) throws InvalidPublicKeyException {
    String algorithm = jwk.getAlgorithm();
    return switch (jwk.getAlgorithm()) {
      case "RS256" -> Algorithm.RSA256((RSAPublicKey) jwk.getPublicKey(), null);
      case "RS384" -> Algorithm.RSA384((RSAPublicKey) jwk.getPublicKey(), null);
      case "RS512" -> Algorithm.RSA512((RSAPublicKey) jwk.getPublicKey(), null);
      case "ES256" -> Algorithm.ECDSA256((ECPublicKey) jwk.getPublicKey(), null);
      case "ES384" -> Algorithm.ECDSA384((ECPublicKey) jwk.getPublicKey(), null);
      case "ES512" -> Algorithm.ECDSA512((ECPublicKey) jwk.getPublicKey(), null);
      default -> throw new UnsupportedBranchException(SimpleMessage.of("Unsupported key algorithm for JWT: {}", algorithm));
    };
  }

  private JWTVerifier jwtVerifier(DecodedJWT jwt) {
    JwkWrapper jwkWrapper = jwkProviders.get(jwt.getIssuer());
    JwtConfig config = jwkWrapper.config();
    String hmac = config.hmac();
    if (hmac != null) {
      return jwtVerifier(Algorithm.HMAC256(hmac), config);
    }
    try {
      Jwk jwk = jwkWrapper.provider().get(jwt.getKeyId());
      return jwtVerifier(algorithm(jwk), config);
    } catch (JwkException e) {
      throw new RestException(RestStatus.UNAUTHORIZED, UserMessage.of(JWK_ERROR, "Error building JWT verifier"), e);
    }
  }

  private JWTVerifier jwtVerifier(Algorithm algorithm, JwtConfig config) {
    Verification verification = JWT.require(algorithm)
        .withIssuer(config.issuer());
    List<String> audiences = config.audiences();
    if (!audiences.isEmpty()) {
      verification = verification.withAnyOfAudience(audiences.toArray(EMPTY_STRING_ARRAY));
    }
    for (String claim : config.claims()) {
      verification = verification.withClaimPresence(claim);
    }
    verification.withClaimPresence(authConfig.userClaim());
    String tenantClaim = authConfig.tenantClaim();
    if (tenantClaim != null) {
      verification.withClaimPresence(tenantClaim);
    }
    return verification.build();
  }

  private static JwkProvider jwkProvider(JwtConfig config) {
    CacheConfig cache = config.cache();
    UnitQuantity<DurationUnit> ttl = cache.ttl();
    try {
      return new JwkProviderBuilder(URI.create(config.jwks()).toURL())
          .cached(cache.size(), ttl.unit().toDuration(ttl.quantity()))
          .build();
    } catch (MalformedURLException | IllegalArgumentException e) {
      throw new ConfigurationException(SimpleMessage.of("Invalid JWKS URL: {}", config.jwks()), e);
    }
  }

  private record JwkWrapper(JwtConfig config, JwkProvider provider) {}

}
