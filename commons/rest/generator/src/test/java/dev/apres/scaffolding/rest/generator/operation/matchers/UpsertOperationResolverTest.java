package dev.apres.scaffolding.rest.generator.operation.matchers;

import java.util.List;

import com.google.common.truth.Truth;
import io.javalin.http.HttpStatus;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

class UpsertOperationResolverTest extends BaseOperationResolverTest implements TestTableAnnotations, TestOpenApi {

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
        withCrud("Foo", stringSchema("date-time")),
        withUpsert(ENTITY_NAME, stringSchema("date-time"))
    );

    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new UpsertOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).hasSize(1);

    Truth.assertThat(output.get(0).operation().getOperationId()).startsWith("upsert");
    Truth.assertThat(resolver.actionResolver(output.get(0))).isEqualTo(Action.UPSERT);
    Truth.assertThat(resolver.entityResolver(output.get(0))).isEqualTo(ENTITY_NAME);
  }

  @Test
  void testPredicateRequestEntityConditionsNotMet() {
    final OpenAPI specification = mockOpenApi(
        withSchema("Entity", stringSchema()),
        withOperation(
            "/", HttpMethod.PUT,
            new Operation()
                .operationId("upserts")
                .responses(responses(HttpStatus.OK, refSchema("Entity")))
        )
    );

    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new UpsertOperationResolver(component.resolver(), table);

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
            "/", HttpMethod.PUT,
            new Operation()
                .operationId("upserts")
                .requestBody(requestBody("EntityInput"))
        )
    );

    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new UpsertOperationResolver(component.resolver(), table);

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
            "/", HttpMethod.PUT,
            new Operation()
                .operationId("upserts")
                .requestBody(requestBody("EntityInput"))
                .responses(responses(HttpStatus.OK, refSchema("NotEntity")))
        )
    );

    final var component = component(specification);
    final var index = component.operationIndex();
    final var resolver = new UpsertOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).isEmpty();
  }

}
