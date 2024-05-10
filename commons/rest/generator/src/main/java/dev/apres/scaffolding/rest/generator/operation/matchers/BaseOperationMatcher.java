package dev.apres.scaffolding.rest.generator.operation.matchers;

import java.util.Map;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import io.javalin.http.HttpStatus;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;

import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;

abstract class BaseOperationMatcher implements PathOperationMatcher {

  // TODO: This must already be defined somewhere, look for it later.
  public static final String CONTENT_TYPE_JSON = "application/json";

  @Nonnull
  protected final Resolver resolver;

  @Nonnull
  protected final HttpStatus expectedSuccessStatus;

  protected BaseOperationMatcher(
      @Nonnull final Resolver resolver,
      @Nonnull final HttpStatus expectedSuccessStatus
  ) {
    this.resolver = resolver;
    this.expectedSuccessStatus = expectedSuccessStatus;
  }

  @Nonnull
  @Override
  public String entityResolver(final PathOperation op) {
    return Objects.requireNonNull(this.responseEntity(op));
  }

  @Nullable
  public String responseEntity(final PathOperation op) {
    final var dataSchema = responseData(op);
    if (null == dataSchema) {
      return null;
    }

    if ("array".equalsIgnoreCase(dataSchema.getType())) {
      return entityNameFromRef(dataSchema.getItems());
    }

    return entityNameFromRef(dataSchema);
  }

  @Nullable
  protected String requestEntity(final PathOperation op) {
    final var requestBody = this.resolver.resolve(op.operation().getRequestBody());
    if (null == requestBody) {
      return null;
    }

    final var content = requestBody.getContent();
    if (content == null) {
      return null;
    }

    final var json = content.get(CONTENT_TYPE_JSON);
    if (null == json) {
      return null;
    }

    return entityNameFromRef(json.getSchema());
  }

  @SuppressWarnings({ "rawtypes" })
  @Nullable
  protected String entityNameFromRef(@Nullable final Schema schema) {
    if (schema == null) {
      return null;
    }

    final var ref = schema.get$ref();
    if (ref == null) {
      return null;
    }

    return Iterables.getLast(Splitter.on('/').split(ref));

  }

  @SuppressWarnings({ "unchecked", "rawtypes" })
  @Nullable
  protected Schema responseData(final PathOperation op) {
    final var success = successResponse(op);
    if (null == success) {
      return null;
    }

    final var content = success.getContent();
    if (content == null) {
      return null;
    }

    final var json = content.get(CONTENT_TYPE_JSON);
    if (null == json) {
      return null;
    }

    final var schema = this.resolver.resolve(json.getSchema());
    if (null == schema) {
      return null;
    }

    final Map<String, Schema> properties = schema.getProperties();
    if (null == properties) {
      return null;
    }

    return properties.get("data");
  }

  @Nullable
  private ApiResponse successResponse(final PathOperation op) {
    if (op.operation().getResponses() == null) {
      return null;
    }

    return op.operation().getResponses().keySet().stream()
        .filter(code -> code.equalsIgnoreCase(Integer.toString(this.expectedSuccessStatus.getCode())))
        .findAny()
        .map(successStatus -> this.resolver.resolve(op.operation().getResponses().get(successStatus)))
        .orElse(null);
  }

}
