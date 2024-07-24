package dev.apres.scaffolding.rest.generator.schema.resolver;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import com.google.common.truth.Truth;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rest.generator.operation.index.TestOpenApiProvider;
import dev.apres.scaffolding.rest.generator.operation.matchers.TestOpenApi;

class ShallowResolverTest implements TestOpenApi, TestOpenApiProvider {

  private final RequestBody expectedRequestBody = requestBody("Entity");
  private final Parameter expectedParameter = idParameter("Entity");
  private final ApiResponse expectedResponse = noContent();
  private final Schema<String> expectedSchema = stringSchema();

  private final OpenAPI spec = new OpenAPI()
      .components(
          new Components()
              .parameters(Map.of("EntityIdentifier", expectedParameter))
              .requestBodies(Map.of("CreateEntityRequest", expectedRequestBody))
              .responses(Map.of("NoContent", expectedResponse))
              .schemas(Map.of("Entity", expectedSchema)
              )
      );

  @Test
  void testResolveRequestBody() {
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    Truth.assertThat(harness.resolve((RequestBody) null)).isNull();
    Truth.assertThat(harness.resolve(expectedRequestBody)).isSameInstanceAs(expectedRequestBody);
    Truth.assertThat(harness.resolve(refRequestBodies("CreateEntityRequest"))).isSameInstanceAs(expectedRequestBody);
  }

  @Test
  void testResolveParameter() {
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    Truth.assertThat(harness.resolve((Parameter) null)).isNull();
    Truth.assertThat(harness.resolve(expectedParameter)).isSameInstanceAs(expectedParameter);
    Truth.assertThat(harness.resolve(refParameter("EntityIdentifier"))).isSameInstanceAs(expectedParameter);
  }

  @Test
  void testResolveApiResponse() {
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    Truth.assertThat(harness.resolve((ApiResponse) null)).isNull();
    Truth.assertThat(harness.resolve(expectedResponse)).isSameInstanceAs(expectedResponse);
    Truth.assertThat(harness.resolve(refApiResponse("NoContent"))).isSameInstanceAs(expectedResponse);
  }

  @Test
  void testResolveSchema() {
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    Truth.assertThat(harness.resolve((Schema<String>) null)).isNull();
    Truth.assertThat(harness.resolve(expectedSchema)).isSameInstanceAs(expectedSchema);
    Truth.assertThat(harness.resolve(refSchema("Entity"))).isSameInstanceAs(expectedSchema);
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Invalid spec, no components defined.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Test
  void testResolveParameterNoComponents() {
    final var input = new Parameter().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI()));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve parameter #/components/parameters/DoesNotExist, specification has no components defined");
  }

  @Test
  void testResolveRequestBodyNoComponents() {
    final var input = new RequestBody().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI()));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve requestBody #/components/requestBodies/DoesNotExist, specification has no components defined");
  }

  @Test
  void testResolveApiResponseNoComponents() {
    final var input = new ApiResponse().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI()));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve response #/components/responses/DoesNotExist, specification has no components defined");
  }

  @Test
  void testResolveSchemaNoComponents() {
    final var input = new Schema<String>().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI()));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve schema #/components/schemas/DoesNotExist, specification has no components defined");
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Invalid spec, components defined, but missing the required section.
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Test
  void testResolveParameterMissingComponentsSection() {
    final var input = new Parameter().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI().components(new Components())));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve parameter #/components/parameters/DoesNotExist, specification has no parameters component defined");
  }

  @Test
  void testResolveRequestMissingComponentsSection() {
    final var input = new RequestBody().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI().components(new Components())));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve requestBody #/components/requestBodies/DoesNotExist, specification has no requestBodies component defined");
  }

  @Test
  void testResolveApiResponseMissingComponentsSection() {
    final var input = new ApiResponse().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI().components(new Components())));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve response #/components/responses/DoesNotExist, specification has no responses component defined");
  }

  @Test
  void testResolveSchemaMissingComponentsSection() {
    final var input = new Schema<String>().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(new OpenAPI().components(new Components())));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve schema #/components/schemas/DoesNotExist, specification has no schemas component defined");
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Unresolvable component names
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Test
  void testResolveParameterDoesNotExist() {
    final var input = new Parameter().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve parameter #/components/parameters/DoesNotExist, specification has no parameter component defined at the given "
            + "reference DoesNotExist");
  }

  @Test
  void testResolveRequestBodyDoesNotExist() {
    final var input = new RequestBody().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve requestBody #/components/requestBodies/DoesNotExist, specification has no requestBody component defined at the given"
            + " reference DoesNotExist");
  }

  @Test
  void testResolveApiResponseDoesNotExist() {
    final var input = new ApiResponse().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve response #/components/responses/DoesNotExist, specification has no response component defined at the given reference"
            + " DoesNotExist");
  }

  @Test
  void testResolveSchemaDoesNotExist() {
    final var input = new Schema<String>().$ref("DoesNotExist");
    final var harness = new ShallowResolver(mockOpenApiProvider(spec));

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.resolve(input));

    Truth.assertThat(cause)
        .hasMessageThat()
        .isEqualTo(
            "could not resolve schema #/components/schemas/DoesNotExist, specification has no schema component defined at the given reference "
            + "DoesNotExist");
  }

}
