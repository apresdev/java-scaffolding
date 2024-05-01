package dev.apres.scaffolding.rest.auth.jwt;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.common.base.Ascii;
import com.google.common.base.Splitter;
import com.google.common.net.HttpHeaders;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.context.AuthContext.Token;
import dev.apres.scaffolding.context.AuthContext.User;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.pubsub.Subscriber;
import dev.apres.scaffolding.rest.RestException;
import dev.apres.scaffolding.rest.RestRequest;
import dev.apres.scaffolding.rest.RestStatus;
import dev.apres.scaffolding.rest.auth.AuthenticationHandler;
import dev.apres.scaffolding.util.Check;

@Singleton
/* default */ class JwtAuthenticationHandler implements AuthenticationHandler, Subscriber<ConfigChangedEvent> {

  private static final String NO_AUTHORIZATION_HEADER = "auth-01";
  private static final String MISSING_SCHEME = "auth-02";
  private static final String INVALID_SCHEME = "auth-03";

  private static final Splitter SCHEME_TOKEN = Splitter.on(' ').limit(2);
  private static final String BEARER = "bearer";

  private JwtAuthConfig config;
  private JwtVerifier jwtVerifier;

  @Inject
  /* default */ JwtAuthenticationHandler() {
    super();
  }

  @Override
  public void authenticate(@Nonnull RestRequest request) {
    Optional<String> authorization = request.headers().first(HttpHeaders.AUTHORIZATION);
    if (authorization.isEmpty()) {
      throw unauthorized(NO_AUTHORIZATION_HEADER, SimpleMessage.of("Missing authorization header"));
    }
    authenticate(authorization.get());
  }

  @Override
  public void onEvent(@Nonnull ConfigChangedEvent event) {
    config(event.newConfig());
  }

  @Inject
  /* default */ void configure(JwtAuthConfig config) {
    config.register(this);
    config(config);
  }

  private void authenticate(String header) {
    List<String> schemeAndToken = SCHEME_TOKEN.splitToList(header);
    Check.that(schemeAndToken.size() == 2)
        .otherwiseThrow(() -> unauthorized(MISSING_SCHEME, SimpleMessage.of("Missing scheme in authorization header")));
    String scheme = schemeAndToken.get(0);
    Check.that(BEARER.equals(Ascii.toLowerCase(scheme)))
        .otherwiseThrow(() -> unauthorized(INVALID_SCHEME, SimpleMessage.of("Invalid scheme in authorization header: '{}'", scheme)));
    String token = schemeAndToken.get(1);
    DecodedJWT jwt = jwtVerifier.verify(token);

    String user = jwt.getClaim(config.userClaim()).asString();
    String tenantClaim = config.tenantClaim();
    String tenant = null;
    if (tenantClaim != null) {
      tenant = jwt.getClaim(tenantClaim).asString();
    }
    AuthContext.get().authenticated(new Token(scheme, token), new User(user, tenant));
  }

  private RestException unauthorized(String code, Message message) {
    return new RestException(RestStatus.UNAUTHORIZED, UserMessage.of(code, message, RestStatus.UNAUTHORIZED.name()));
  }

  private void config(JwtAuthConfig config) {
    this.config = config;
    this.jwtVerifier = new JwtVerifier(config);
  }

}
