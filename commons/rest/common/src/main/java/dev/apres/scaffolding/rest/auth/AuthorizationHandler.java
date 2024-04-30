package dev.apres.scaffolding.rest.auth;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.RestRequest;

public interface AuthorizationHandler {

  void authorize(@Nonnull RestRequest request);

}
