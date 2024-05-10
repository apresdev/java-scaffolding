package dev.apres.scaffolding.rest.generator.operation.matchers;

import java.util.List;

import com.google.common.truth.Truth;
import io.javalin.http.HttpStatus;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

class CreateOperationResolverTest extends BaseOperationResolverTest implements TestTableAnnotations, TestOpenApi {

  private static final String ENTITY_NAME = "Widget";

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Mocks
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

  /**
   * The table annotation, used to get the operation id pattern.
   */
  Table table = mockTable();

  @Test
  void testResolver() {
    final var specification = mockOpenApi(
        withCrud(ENTITY_NAME, stringSchema("date-time"))
    );

    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).hasSize(1);

    Truth.assertThat(output.get(0).operation().getOperationId()).startsWith("create");
    Truth.assertThat(resolver.actionResolver(output.get(0))).isEqualTo(Action.CREATE);
    Truth.assertThat(resolver.entityResolver(output.get(0))).isEqualTo(ENTITY_NAME);
  }

  @Test
  void testPredicateRequestEntityConditionsNotMet() {
    final OpenAPI specification = mockOpenApi(
        withSchema("Entity", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("creates")
                .responses(responses(HttpStatus.CREATED, refSchema("Entity")))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testPredicateResponseEntityConditionsNotMet() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("creates")
                .requestBody(requestBody("EntityInput"))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testPredicateRequestResponseEntityConditionsNotMet() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("creates")
                .requestBody(requestBody("EntityInput"))
                .responses(responses(HttpStatus.CREATED, refSchema("NotEntity")))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testRequestWithNoContent() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("createEntity")
                .requestBody(new RequestBody())
                .responses(responses(HttpStatus.CREATED, refSchema("NotEntity")))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testRequestWithNoJson() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("createEntity")
                .requestBody(new RequestBody().content(new Content()))
                .responses(responses(HttpStatus.CREATED, refSchema("NotEntity")))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testResponseWithNoContent() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("createEntity")
                .responses(
                    new ApiResponses()
                        .addApiResponse("201", new ApiResponse())
                )
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testResponseWithNoJson() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("createEntity")
                .responses(
                    new ApiResponses()
                        .addApiResponse("201", new ApiResponse().content(new Content()))
                )
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testResponseWithNoSchema() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("createEntity")
                .responses(
                    new ApiResponses()
                        .addApiResponse(
                            "201",
                            new ApiResponse()
                                .content(
                                    new Content()
                                        .addMediaType("application/json", new MediaType())
                                )
                        )
                )
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testResponseWithNonStandardApi() {
    final OpenAPI specification = mockOpenApi(
        withSchema("EntityInput", stringSchema()),
        withOperation(
            "/", HttpMethod.POST,
            new Operation()
                .operationId("createEntity")
                .responses(
                    new ApiResponses()
                        .addApiResponse(
                            "201",
                            new ApiResponse()
                                .content(
                                    new Content()
                                        .addMediaType(
                                            "application/json",
                                            new MediaType()
                                                .schema(stringSchema())
                                        )
                                )
                        )
                )
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new CreateOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

}
