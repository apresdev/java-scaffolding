package dev.apres.scaffolding.db.table;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.entity.Createable;
import dev.apres.scaffolding.entity.Deleteable;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.Updateable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.property.PropertyBasedObject;

@SuppressWarnings("PMD.TooManyStaticImports")
public interface TestDelegateTableDbConnector {

  DelegatedTableConnector delegateTo(@Nonnull TableDbConnector connector);

  @Test
  default void testList() {
    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var harness = delegateTo(delegate);

    assertDoesNotThrow(
        () -> harness.list(ValidatingTableConnectorTest.TestModel.class, collection, null, null)
    );

    verify(delegate, times(1)).list(any(), any(), any(), any());

  }

  @Test
  default void testQuery() {
    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var harness = delegateTo(delegate);
    final var filter = mock(ConditionalExpression.class);

    assertDoesNotThrow(
        () -> harness.query(ValidatingTableConnectorTest.TestModel.class, collection, filter, null, null)
    );

    verify(delegate, times(1)).query(any(), any(), any(), any(), any());

  }

  @Test
  default void testCreate() {

    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var input = mock(TestModelInput.class);
    final var harness = delegateTo(delegate);

    assertDoesNotThrow(
        () -> harness.create(
            ValidatingTableConnectorTest.TestModel.class,
            collection,
            ValidatingTableConnectorTest.TestModelInput.class,
            input,
            TableDbConnector::defaultIdentifier
        )
    );
    verify(delegate, times(1)).create(any(), any(), any(), any(), any());

  }

  @Test
  default void testRetrieve() {

    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var harness = delegateTo(delegate);

    assertDoesNotThrow(
        () -> harness.retrieve(ValidatingTableConnectorTest.TestModel.class, "", collection)
    );

    verify(delegate, times(1)).retrieve(any(), any(), any());

  }

  @Test
  default void testUpdate() {

    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var input = mock(TestModelInput.class);
    final var harness = delegateTo(delegate);

    assertDoesNotThrow(
        () -> harness.update(ValidatingTableConnectorTest.TestModel.class, "", collection, ValidatingTableConnectorTest.TestModelInput.class, input)
    );
    verify(delegate, times(1)).update(any(), any(), any(), any(), any());
  }

  @Test
  default void testDelete() {

    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var harness = delegateTo(delegate);

    assertDoesNotThrow(
        () -> harness.delete(ValidatingTableConnectorTest.TestModel.class, "", collection)
    );
    verify(delegate, times(1)).delete(any(), any(), any());
  }

  @Test
  default void testUpsert() {

    final var delegate = mock(TableDbConnector.class);
    final var collection = mock(TableKey.class);
    final var input = mock(TestModelInput.class);
    final var harness = delegateTo(delegate);

    assertDoesNotThrow(
        () -> harness.upsert(
            TestModel.class,
            "foo",
            collection,
            TestModelInput.class,
            input
        )
    );
    verify(delegate, times(1)).upsert(any(), any(), any(), any(), any());

  }

  @Test
  default void testTerminate() {
    final var delegate = mock(TableDbConnector.class);
    final var terminator = mock(Terminator.class);

    final var harness = delegateTo(delegate);

    // Should delegate the register call.
    assertDoesNotThrow(() -> harness.register(terminator));
    verify(delegate, times(1)).register(eq(terminator));

    // Should not call the delegate, this should be handled by the delegated register.
    assertDoesNotThrow(harness::terminate);
    verify(delegate, times(0)).terminate();
  }

  interface TestModel extends Createable, Updateable, Deleteable, Identifiable<String> {}

  interface TestModelInput extends PropertyBasedObject<ValidatingTableConnectorTest.TestModelInput> {}

}
