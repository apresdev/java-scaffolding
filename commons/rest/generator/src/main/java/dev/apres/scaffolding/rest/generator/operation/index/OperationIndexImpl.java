package dev.apres.scaffolding.rest.generator.operation.index;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;

import com.google.common.collect.ImmutableMap;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;

import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiModule.Unresolved;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.util.Check;

/**
 * The OperationIndex is used to efficiently look up OpenAPI values from a given operation identifier.
 */
/* default */ class OperationIndexImpl implements OperationIndex {

  @Nonnull
  private final OpenApiProvider provider;
  /**
   * The internal index of operation name to PathOperation.
   */
  @Nullable
  private Map<String, OperationIndex.PathOperation> index;

  /**
   * Creates an instance of an OperationIndex.
   *
   * @param provider the provider of the OpenAPI specification to index.
   */
  @Inject
  /* default */ OperationIndexImpl(@Unresolved @Nonnull final OpenApiProvider provider) {
    Check.notNull(provider, "provider");
    this.provider = provider;
  }

  @Override
  public OpenAPI specification() {
    return this.provider.get();
  }

  @Override
  public String getPath(@Nonnull final OpenApi.Operation operation) {
    this.init();
    return Optional.ofNullable(Objects.requireNonNull(this.index).get(operation.value()))
        .map(PathOperation::path)
        .orElseThrow(() -> new UnsupportedOperationException(operation.value()));
  }

  @Override
  public HandlerType getHandlerType(@Nonnull final OpenApi.Operation operation) {
    this.init();
    return Optional.ofNullable(Objects.requireNonNull(this.index).get(operation.value()))
        .map(PathOperation::method)
        .orElseThrow(() -> new UnsupportedOperationException(operation.value()));
  }

  @Override
  public Operation getOperation(@Nonnull final OpenApi.Operation operation) {
    this.init();
    return Optional.ofNullable(Objects.requireNonNull(this.index).get(operation.value()))
        .map(PathOperation::operation)
        .orElseThrow(() -> new UnsupportedOperationException(operation.value()));
  }

  @Override
  public OperationIndex.PathOperation getPathOperation(@Nonnull final OpenApi.Operation operation) {
    this.init();
    return Optional.ofNullable(Objects.requireNonNull(this.index).get(operation.value()))
        .orElseThrow(() -> new UnsupportedOperationException(operation.value()));
  }

  @Override
  public Stream<OperationIndex.PathOperation> operations() {
    this.init();
    return Objects.requireNonNull(this.index).values().stream();
  }

  @Override
  public void init() {
    if (null == this.index) {
      this.index = indexOperations(provider.get());
    }
  }

  private Map<String, PathOperation> indexOperations(@Nonnull final OpenAPI specification) {

    final ImmutableMap.Builder<String, PathOperation> builder = ImmutableMap.builder();

    // Iterate through each path
    specification.getPaths().forEach((path, value) -> {

      // Iterate through each method
      value.readOperationsMap().forEach((method, operation) -> {

        // Index the operation.

        builder.put(
            operation.getOperationId(),
            new PathOperation(path, operation, HandlerType.valueOf(method.name()))
        );
      });
    });

    return builder.build();
  }

}
