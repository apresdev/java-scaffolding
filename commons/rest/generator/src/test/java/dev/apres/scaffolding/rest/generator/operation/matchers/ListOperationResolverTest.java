package dev.apres.scaffolding.rest.generator.operation.matchers;

import java.util.List;

import com.google.common.truth.Truth;
import io.javalin.http.HttpStatus;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

class ListOperationResolverTest extends BaseOperationResolverTest implements TestTableAnnotations, TestOpenApi {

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
    final var resolver = new ListOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).hasSize(1);

    Truth.assertThat(output.get(0).operation().getOperationId()).startsWith("list");
    Truth.assertThat(resolver.actionResolver(output.get(0))).isEqualTo(Action.LIST);
    Truth.assertThat(resolver.entityResolver(output.get(0))).isEqualTo(ENTITY_NAME);
  }

  @Test
  void testPredicateRequestEntityConditionsNotMet() {
    final OpenAPI specification = mockOpenApi(
        withSchema("Entity", stringSchema()),
        withOperation(
            "/", HttpMethod.GET,
            new Operation()
                .operationId("listen")
                .responses(responses(HttpStatus.OK, refSchema("Entity")))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new ListOperationResolver(component.resolver(), table);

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
            "/", HttpMethod.GET,
            new Operation()
                .operationId("listen")
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new ListOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testNonArrayResponse() {
    final OpenAPI specification = mockOpenApi(
        withOperation(
            "/", HttpMethod.GET,
            new Operation()
                .operationId("listen")
                .responses(responses(HttpStatus.OK, stringSchema()))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new ListOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testItemsNotRef() {
    final OpenAPI specification = mockOpenApi(
        withOperation(
            "/", HttpMethod.GET,
            new Operation()
                .operationId("listen")
                .responses(responses(HttpStatus.OK, arraySchema(stringSchema())))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new ListOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

  @Test
  void testNoItems() {
    final OpenAPI specification = mockOpenApi(
        withOperation(
            "/", HttpMethod.GET,
            new Operation()
                .operationId("listen")
                .responses(responses(HttpStatus.OK, new Schema().type("array")))
        )
    );
    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new ListOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

}
