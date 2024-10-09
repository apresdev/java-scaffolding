package dev.apres.scaffolding.rest.auth.jwt;

import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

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
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.util.Check;

@Singleton
    /* default */ class JwtAuthenticationHandler implements AuthenticationHandler, Subscriber<ConfigChangedEvent> {

  private static final String NO_AUTHORIZATION_HEADER = "auth-01";
  private static final String MISSING_SCHEME = "auth-02";
  private static final String INVALID_SCHEME = "auth-03";

  private static final Splitter SCHEME_TOKEN = Splitter.on(' ').limit(2);
  private static final String BEARER = "bearer";
  private final List<JwtProcessor> jwtProcessors;
  private JwtAuthConfig config;
  private JwtVerifier jwtVerifier;

  @Inject
    /* default */ JwtAuthenticationHandler(@Nonnull final Set<JwtProcessor> jwtProcessors) {
    super();
    this.jwtProcessors = Sortable.sort(jwtProcessors);
  }

  @Override
  public void authenticate(@Nonnull final RestRequest request) {
    final var authorization = request.headers().first(HttpHeaders.AUTHORIZATION);
    if (authorization.isEmpty()) {
      throw unauthorized(NO_AUTHORIZATION_HEADER, SimpleMessage.of("Missing authorization header"));
    }
    authenticate(authorization.get());
  }

  @Override
  public void onEvent(@Nonnull final ConfigChangedEvent event) {
    config(event.newConfig());
  }

  @Inject
    /* default */ void configure(@Nonnull final JwtAuthConfig config) {
    config.register(this);
    config(config);
  }

  private void authenticate(final String header) {
    final var schemeAndToken = SCHEME_TOKEN.splitToList(header);
    Check.that(schemeAndToken.size() == 2)
        .otherwiseThrow(() -> unauthorized(MISSING_SCHEME, SimpleMessage.of("Missing scheme in authorization header")));
    final var scheme = schemeAndToken.get(0);
    Check.that(BEARER.equals(Ascii.toLowerCase(scheme)))
        .otherwiseThrow(() -> unauthorized(INVALID_SCHEME, SimpleMessage.of("Invalid scheme in authorization header: '{}'", scheme)));
    final var token = schemeAndToken.get(1);
    final var jwt = jwtVerifier.verify(token);

    final var user = jwt.getClaim(config.userClaim()).asString();
    final var tenantClaim = config.tenantClaim();
    String tenant = null;
    if (tenantClaim != null) {
      tenant = jwt.getClaim(tenantClaim).asString();
    }
    AuthContext.get().authenticated(new Token(scheme, token), new User(user, tenant));

    // Invoke all registered JWT processors.
    for (final var jwtProcessor : this.jwtProcessors) {
      jwtProcessor.process(jwt);
    }
  }

  @Nonnull
  private RestException unauthorized(final String code, final Message message) {
    return new RestException(RestStatus.UNAUTHORIZED, UserMessage.of(code, message, RestStatus.UNAUTHORIZED.name()));
  }

  private void config(final JwtAuthConfig config) {
    this.config = config;
    this.jwtVerifier = new JwtVerifier(config);
  }

}
