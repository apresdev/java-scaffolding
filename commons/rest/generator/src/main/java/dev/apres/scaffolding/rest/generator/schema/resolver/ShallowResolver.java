package dev.apres.scaffolding.rest.generator.schema.resolver;

import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.English;

/* default */ class ShallowResolver implements Resolver {

  @Nonnull
  private final OpenApiProvider provider;

  @Inject
    /* default */ ShallowResolver(@Unresolved @Nonnull final OpenApiProvider provider) {
    this.provider = provider;
  }

  @Override
  @Nullable

  public Parameter resolve(@Nullable final Parameter component) {
    return shallowResolve(component, "parameter", Parameter::get$ref, Components::getParameters);
  }

  @Override
  public RequestBody resolve(@Nullable final RequestBody component) {
    return shallowResolve(component, "requestBody", RequestBody::get$ref, Components::getRequestBodies);
  }

  @Override
  @Nullable
  public ApiResponse resolve(@Nullable final ApiResponse component) {
    return shallowResolve(component, "response", ApiResponse::get$ref, Components::getResponses);
  }

  @Override
  @SuppressWarnings("rawtypes")
  @Nullable
  public Schema resolve(@Nullable final Schema component) {
    return shallowResolve(component, "schema", Schema::get$ref, Components::getSchemas);
  }

  @SuppressWarnings("DataFlowIssue")
  @Nullable
  private <T> T shallowResolve(
      @Nullable final T component,
      @Nonnull final String type,
      @Nonnull final Function<T, String> getRef,
      @Nonnull final Function<Components, Map<String, T>> getComponentMap
  ) {
    Check.notNull(type, "type");
    Check.notNull(getRef, "getRef");
    Check.notNull(getComponentMap, "getComponentMap");

    if (null == component) {
      return null;
    }

    final var ref = getRef.apply(component);
    if (null == ref) {
      return component;
    }

    final var components = this.provider.get().getComponents();
    Check.that(components != null)
        .otherwise(
            () -> SimpleMessage.of(
                "could not resolve {} {}, specification has no components defined",
                type,
                ref
            )
        );

    final var container = getComponentMap.apply(components);
    Check.that(container != null)
        .otherwise(
            () -> SimpleMessage.of(
                "could not resolve {} {}, specification has no {} component defined",
                type,
                ref,
                English.pluralize(type)
            )
        );

    final var name = Iterables.getLast(Splitter.on('/').split(ref));
    final var resolved = container.get(name);
    Check.that(resolved != null)
        .otherwise(
            () -> SimpleMessage.of(
                "could not resolve {} {}, specification has no {} component defined at the given reference {}",
                type,
                ref,
                type,
                name
            )
        );

    return resolved;
  }

}
