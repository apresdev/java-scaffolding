package dev.apres.scaffolding.rest.generator.schema.resolver;

import javax.annotation.Nullable;

import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;

/**
 * The {@link Resolver} is used to auto-resolve shallow "$ref" references in an OpenApi schema, resolving a single level, directly into the
 * specifications components section.
 *
 * <p>If the component contains a "$ref" reference, then the component is looked up in the "#/components/TYPE" section of the provided
 * {@link dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved} specification.</p>
 *
 * <p>The same component instance is returned if the component is already a concrete instance.</p>
 */
public interface Resolver {

  /**
   * Optionally performs a single level of reference resolving, looking for the value in the {@code "#/components/parameters"} section.
   *
   * @param component the component to resolve.
   * @return the resolved component, or null if the input value was null.
   */
  @Nullable
  Parameter resolve(@Nullable Parameter component);

  /**
   * Optionally performs a single level of reference resolving, looking for the value in the {@code "#/components/requestBodies"} section.
   *
   * @param component the component to resolve.
   * @return the resolved component, or null if the input value was null.
   */
  @Nullable
  RequestBody resolve(@Nullable RequestBody component);

  /**
   * Optionally performs a single level of reference resolving, looking for the value in the {@code "#/components/responses"} section.
   *
   * @param component the component to resolve.
   * @return the resolved component, or null if the input value was null.
   */
  @Nullable
  ApiResponse resolve(@Nullable ApiResponse component);

  /**
   * Optionally performs a single level of reference resolving, looking for the value in the {@code "#/components/schemas"} section.
   *
   * @param component the component to resolve.
   * @return the resolved component, or null if the input value was null.
   */
  @SuppressWarnings("rawtypes")
  @Nullable
  Schema resolve(@Nullable Schema component);

}
