package dev.apres.scaffolding.rest.javalin.admin;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.http.Context;

@Singleton
/* default */ class HealthCheck {

  @Inject
  /* default */ HealthCheck() {
    super();
  }

  /* default */ void healthCheck(Context context) {
    context.json("ok");
  }

}
