package dev.apres.scaffolding.rest.generator.test.cases;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.openapi.OpenApiProvider;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.rest.generator.operation.matchers.TestOpenApi;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.rest.generator.test.models.ModelGeneratorGenerator;
import dev.apres.scaffolding.test.BaseTest;

class IntegrationTestGeneratorImplTest extends BaseTest implements TestOpenApi {

  @Mock
  ProcessorContext processorContext;
  @Mock
  OpenApiProvider openApiProvider;
  @Mock
  ModelGeneratorGenerator modelGenerator;
  @Mock
  OperationIndex operationIndex;
  @Mock
  Resolver resolver;

  OpenAPI openApi = mockOpenApi(withCrud("Entity", stringSchema()));

  @BeforeEach
  void setUp() {
    doReturn(openApi).when(openApiProvider).get();
  }

  @Test
  void testGenerateUnsupportedAction() {

    final var harness = new IntegrationTestGeneratorImpl(
        openApiProvider, modelGenerator, operationIndex, resolver, Set.of());

    final var operation = mock(OpenApi.Operation.class);
    doReturn(Action.QUERY).when(operation).action();

    doReturn(new Schema<>()).when(resolver).resolve(any(Schema.class));

    final var context = _TestGeneratorContext.builder()
        .processorContext(processorContext)
        .index(ImmutableMultimap.of("Entity", operation))
        .packageName("com.test")
        .className("MyTest")
        .build();

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.generate(context));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("unsupported action QUERY");
  }

  @Test
  void testGenerateUndefinedSchema() {

    final var harness = new IntegrationTestGeneratorImpl(
        openApiProvider, modelGenerator, operationIndex, resolver,
        Set.of(new ListTestGenerator(resolver, modelGenerator))
    );

    final var operation = mock(OpenApi.Operation.class);
    doReturn(Action.LIST).when(operation).action();
    doReturn("Entity").when(operation).entity();
    doReturn("listEntities").when(operation).value();

    doReturn(new PathOperation("/entities", openApi.getPaths().get("/entities").getGet(), HandlerType.GET))
        .when(operationIndex).getPathOperation(any());

    doReturn(new Schema<>()).when(resolver).resolve(any(Schema.class));

    final var context = _TestGeneratorContext.builder()
        .processorContext(processorContext)
        .index(ImmutableMultimap.of("Entity", operation))
        .packageName("com.test")
        .className("MyTest")
        .build();

    openApi.getComponents().getSchemas().remove("Entity");

    final var cause = assertThrows(InvalidArgumentException.class, () -> harness.generate(context));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("schema [Entity] has no properties");
  }

}
