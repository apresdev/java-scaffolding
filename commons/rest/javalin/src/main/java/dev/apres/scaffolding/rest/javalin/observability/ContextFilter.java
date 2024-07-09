package dev.apres.scaffolding.rest.javalin.observability;

import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.context.Context;

@Singleton
/* default */ class ContextFilter {

  @Inject
  /* default */ ContextFilter() {
    super();
  }

  /* default */ void reset() {
    Context.reset();
  }

}
