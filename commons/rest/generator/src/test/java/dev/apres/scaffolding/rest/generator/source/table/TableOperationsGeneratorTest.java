package dev.apres.scaffolding.rest.generator.source.table;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.generator.annotproc.ProcessorContext;
import dev.apres.scaffolding.generator.java.ProcessedType;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.DaggerModuleProcessor;
import dev.apres.scaffolding.rest.generator.OpenApi;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.test.BaseTest;

class TableOperationsGeneratorTest extends BaseTest {

  @Mock
  OpenApi.Operation operation;

  @Mock
  ProcessorContext processorContext;

  @Mock
  ProcessedType<OpenApi> processedType;

  @Mock
  DaggerModuleProcessor daggerModuleProcessor;

  @BeforeEach
  void setUp() {
    doReturn(Action.QUERY).when(operation).action();
  }

  @Test
  void testGenerateOperation() {
    final var context = _OperationGeneratorContext.builder()
        .processorContext(processorContext)
        .processedType(processedType)
        .daggerModuleProcessor(daggerModuleProcessor)
        .packageName("foo")
        .build();

    final var harness = new TableOperationsGenerator(
        mock(OperationIndex.class),
        Set.of()
    );

    final var cause = assertThrows(
        UnsupportedOperationException.class,
        () -> harness.generateOperation(context, operation)
    );

    Truth.assertThat(cause).hasMessageThat().startsWith("unsupported table operation");

  }

}
