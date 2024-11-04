package dev.apres.scaffolding.rest.javalin.auth;

import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;
import io.javalin.http.HandlerType;

import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.http.HttpHeaders.HttpHeadersBuilder;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.http.HttpQueryStringParameters.HttpQueryStringParametersBuilder;
import dev.apres.scaffolding.pubsub.Subscriber;
import dev.apres.scaffolding.rest.PathBasedConfig;
import dev.apres.scaffolding.rest.RestRequest;
import dev.apres.scaffolding.rest._RestRequest;
import dev.apres.scaffolding.rest.auth.AuthConfig;
import dev.apres.scaffolding.rest.auth.AuthenticationHandler;
import dev.apres.scaffolding.rest.auth.AuthorizationHandler;

@Singleton
/* default */ class AuthHandler implements Subscriber<ConfigChangedEvent> {

  private final AuthenticationHandler authn;
  private final AuthorizationHandler authz;
  private AuthConfig config;

  @Inject
  /* default */ AuthHandler(AuthenticationHandler authn, AuthorizationHandler authz) {
    super();
    this.authn = authn;
    this.authz = authz;
  }

  @Override
  public void onEvent(@Nonnull ConfigChangedEvent event) {
    this.config = event.newConfig();
  }

  /* default */ void handle(@Nonnull Context context) {
    handle(context, config.authentication(), authn::authenticate);
    handle(context, config.authorization(), authz::authorize);
  }

  @Inject
  /* default */ void configure(AuthConfig config) {
    config.register(this);
    this.config = config;
  }

  private void handle(Context context, Iterable<? extends PathBasedConfig> pathBasedConfigs, Consumer<? super RestRequest> delegate) {
    if (context.method() == HandlerType.OPTIONS) {
      return;
    }
    String path = context.path();
    for (PathBasedConfig pathConfig : pathBasedConfigs) {
      if (pathConfig.applies(path)) {
        if (pathConfig.state().enabled()) {
          delegate.accept(_RestRequest.builder()
                              .method(HttpMethod.valueOf(context.method().toString()))
                              .path(path)
                              .parameters(new HttpQueryStringParametersBuilder()
                                              .set(context.queryParamMap())
                                              .queryStringParameters())
                              .headers(new HttpHeadersBuilder()
                                           .put(context.headerMap())
                                           .httpHeaders())
                              .build());
        }
        break;
      }
    }
  }

}
