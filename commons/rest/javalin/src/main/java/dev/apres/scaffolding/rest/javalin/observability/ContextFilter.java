package dev.apres.scaffolding.rest.javalin.observability;

import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.context.ContextData;

@Singleton
/* default */ class ContextFilter {

  private static final String CONTEXT_ATTRIBUTE = "__ast_ctx";

  @Inject
  /* default */ ContextFilter() {
    super();
  }

  /* default */ void reset(io.javalin.http.Context ctx) {
    // the logging filter runs after all the handlers, put a copy of the thread-local context in the Javalin context for the logging filter
    ctx.attribute(CONTEXT_ATTRIBUTE, Context.get().copy());
    Context.reset();
  }

  /* default */ static void runWithContext(io.javalin.http.Context ctx, Runnable runnable) {
    try {
      final ContextData context = ctx.attribute(CONTEXT_ATTRIBUTE);
      if (context != null) {
        Context.restore(context);
      }
      runnable.run();
    } finally {
      Context.reset();
    }
  }

}
