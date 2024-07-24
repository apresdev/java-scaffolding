package dev.apres.scaffolding.rest.generator.operation.matchers;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.Operation;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;

class DeleteOperationResolverTest extends BaseOperationResolverTest implements TestTableAnnotations, TestOpenApi {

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
    final var resolver = new DeleteOperationResolver(component.resolver(), table);

    final List<PathOperation> output = index.operations()
        .filter(resolver::predicate)
        .toList();

    Truth.assertThat(output).hasSize(1);

    Truth.assertThat(output.get(0).operation().getOperationId()).startsWith("delete");
    Truth.assertThat(resolver.actionResolver(output.get(0))).isEqualTo(Action.DELETE);
    Truth.assertThat(resolver.entityResolver(output.get(0))).isEqualTo(ENTITY_NAME);
  }

  @Test
  void testEntityResolverMatchConditionNotMet() {
    final var specification = mockOpenApi(
        withCrud(ENTITY_NAME, stringSchema("date-time"))
    );

    final var component = component(specification);
    final var resolver = new DeleteOperationResolver(component.resolver(), table);

    final var cause = assertThrows(InvalidArgumentException.class, () ->
        resolver.entityResolver(new PathOperation("", new Operation().operationId("notDelete"), HandlerType.POST)));

    Truth.assertWithMessage("should fail if the operationId does not match the original pattern")
        .that(cause)
        .hasMessageThat()
        .isEqualTo("failed to extract entity for DELETE operation notDelete");
  }

}
