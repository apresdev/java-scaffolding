package dev.apres.scaffolding.rest.javalin;

import io.javalin.router.Endpoint;

import dev.apres.scaffolding.sort.Sortable;

public record OrderedHandler(Endpoint handler, int order) implements Sortable {

  public static final int CONTEXT_ORDER = Sortable.last();
  public static final int TRACING_AFTER_ORDER = Sortable.before(CONTEXT_ORDER);
  public static final int TRACING_BEFORE_ORDER = 0;
  public static final int HEADER_ORDER = Sortable.after(TRACING_BEFORE_ORDER);
  public static final int AUTH_ORDER = Sortable.after(HEADER_ORDER);
  public static final int AFTER_AUTH = Sortable.after(AUTH_ORDER);

}
