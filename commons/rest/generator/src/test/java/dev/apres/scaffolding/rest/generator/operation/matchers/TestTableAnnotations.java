package dev.apres.scaffolding.rest.generator.operation.matchers;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.function.Consumer;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.rest.generator.Table;

@SuppressWarnings("unchecked")
public interface TestTableAnnotations {

  default Table mockTable() {
    return mockTable(
        mockEntityPattern(),
        mockOperationPatterns()
    );
  }

  default Table mockTable(@Nonnull final Table.OperationsPattern operationsPattern) {
    return mockTable(
        mockEntityPattern(),
        operationsPattern
    );
  }

  default Table mockTable(@Nonnull final Table.EntityPattern entityPattern) {
    return mockTable(
        entityPattern,
        mockOperationPatterns()
    );
  }

  default Table mockTable(
      @Nonnull final Table.EntityPattern entityPattern,
      @Nonnull final Table.OperationsPattern operationsPattern
  ) {

    final var table = mock(Table.class);
    doReturn(operationsPattern).when(table).operations();
    doReturn(entityPattern).when(table).entities();

    return table;
  }

  default Table.EntityPattern mockEntityPattern(
      @Nonnull final Consumer<Table.EntityPattern>... options
  ) {

    final var entityPattern = mock(Table.EntityPattern.class);
    doReturn(false).when(entityPattern).includeAll();
    doReturn(new String[] {}).when(entityPattern).includeEntities();
    doReturn(new String[] {}).when(entityPattern).excludeEntities();

    for (final var option : options) {
      option.accept(entityPattern);
    }

    return entityPattern;
  }

  default Table.OperationsPattern mockOperationPatterns() {
    final var operationsPattern = mock(Table.OperationsPattern.class);

    when(operationsPattern.listPattern()).thenReturn("list(.*)");
    when(operationsPattern.createPattern()).thenReturn("create(.*)");
    when(operationsPattern.retrievePattern()).thenReturn("retrieve(.*)");
    when(operationsPattern.updatePattern()).thenReturn("update(.*)");
    when(operationsPattern.deletePattern()).thenReturn("delete(.*)");
    when(operationsPattern.upsertPattern()).thenReturn("upsert(.*)");

    return operationsPattern;
  }

  default Consumer<Table.EntityPattern> allEntities(final boolean includeAll) {
    return entityPattern -> doReturn(includeAll).when(entityPattern).includeAll();
  }

  default Consumer<Table.EntityPattern> includeEntities(@Nonnull final String... entities) {
    return entityPattern -> doReturn(entities).when(entityPattern).includeEntities();
  }

  default Consumer<Table.EntityPattern> excludeEntities(@Nonnull final String... entities) {
    return entityPattern -> doReturn(entities).when(entityPattern).excludeEntities();
  }

}
