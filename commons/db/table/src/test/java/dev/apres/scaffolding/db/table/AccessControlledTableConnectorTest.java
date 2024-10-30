package dev.apres.scaffolding.db.table;

import static dev.apres.scaffolding.rule.access.AccessControlDecisions.allow;
import static dev.apres.scaffolding.rule.access.AccessControlDecisions.deny;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.test.BaseTest;

class AccessControlledTableConnectorTest extends BaseTest {

  static final String DB_UNDER_TEST = "MyDb";
  static final TableKey collection = TableKey.parse("Test:AccessControlledTableConnectorTest");
  static final EntityName entityName = EntityName.fromClass(MyTestModel.class);

  @Mock
  RuleEngine<TableFacts, AccessControlDecision> ruleEngine;

  @Test
  void testTerminate() {
    final var delegate = mock(TableDbConnector.class);
    final var terminator = mock(Terminator.class);

    final var harness = new AccessControlledTableConnector(DB_UNDER_TEST, delegate, ruleEngine);

    // Should delegate the register call.
    assertDoesNotThrow(() -> harness.register(terminator));
    verify(delegate, times(1)).register(eq(terminator));

    // Should not call the delegate, this should be handled by the delegated register.
    assertDoesNotThrow(harness::terminate);
    verify(delegate, times(0)).terminate();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("operations")
  void testAccessDenied(
      @Nonnull final String name,
      @Nonnull final Consumer<TableDbConnector> operation,
      @Nonnull final Action action
  ) {
    doReturn(List.of(deny())).when(ruleEngine).execute(any());

    final var delegate = mock(TableDbConnector.class);
    final var harness = new AccessControlledTableConnector(DB_UNDER_TEST, delegate, ruleEngine);

    final var cause = assertThrows(
        AccessForbiddenException.class,
        () -> operation.accept(harness)
    );

    // Ensure the proper facts were passed to the rule engine.
    verify(ruleEngine, times(1))
        .execute(
            eq(
                TableFacts.from(DB_UNDER_TEST, collection, entityName, action)
            )
        );

    Truth.assertThat(cause).isNotNull();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("operations")
  void testAccessDeniedOnNoDecision(
      @Nonnull final String name,
      @Nonnull final Consumer<TableDbConnector> operation,
      @Nonnull final Action action
  ) {
    doReturn(List.of()).when(ruleEngine).execute(any());

    final var delegate = mock(TableDbConnector.class);
    final var harness = new AccessControlledTableConnector(DB_UNDER_TEST, delegate, ruleEngine);

    final var cause = assertThrows(
        AccessForbiddenException.class,
        () -> operation.accept(harness)
    );

    // Ensure the proper facts were passed to the rule engine.
    verify(ruleEngine, times(1))
        .execute(
            eq(
                TableFacts.from(DB_UNDER_TEST, collection, entityName, action)
            )
        );

    Truth.assertThat(cause).isNotNull();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("operations")
  void testAccessGranted(
      @Nonnull final String name,
      @Nonnull final Consumer<TableDbConnector> operation,
      @Nonnull final Action action,
      @Nonnull final Consumer<TableDbConnector> validator
  ) {
    doReturn(List.of(allow())).when(ruleEngine).execute(any());

    final var delegate = mock(TableDbConnector.class);
    final var harness = new AccessControlledTableConnector(DB_UNDER_TEST, delegate, ruleEngine);

    assertDoesNotThrow(
        () -> operation.accept(harness)
    );

    // Ensure the proper facts were passed to the rule engine.
    verify(ruleEngine, times(1))
        .execute(
            eq(
                TableFacts.from(DB_UNDER_TEST, collection, entityName, action)
            )
        );

    // Run the validator to ensure the delegate was called.
    validator.accept(delegate);
  }

  static Consumer<TableDbConnector> list() {
    return connector -> connector.list(
        MyTestModel.class, collection, null, null
    );
  }

  static Consumer<TableDbConnector> create() {
    return connector -> connector.create(
        MyTestModel.class,
        collection,
        MyTestModel.class,
        mock(MyTestModel.class),
        TableDbConnector::defaultIdentifier
    );
  }

  static Consumer<TableDbConnector> retrieve() {
    return connector -> connector.retrieve(
        MyTestModel.class,
        "myIdentifier",
        collection
    );
  }

  static Consumer<TableDbConnector> update() {
    return connector -> connector.update(
        MyTestModel.class,
        "myIdentifier",
        collection,
        MyTestModel.class,
        mock(MyTestModel.class)
    );
  }

  static Consumer<TableDbConnector> delete() {
    return connector -> connector.delete(
        MyTestModel.class,
        "myIdentifier",
        collection
    );
  }

  static Consumer<TableDbConnector> upsert() {
    return connector -> connector.upsert(
        MyTestModel.class,
        "myIdentifier",
        collection,
        MyTestModel.class,
        mock(MyTestModel.class)
    );
  }

  static Consumer<TableDbConnector> verifyList() {
    return connector -> verify(connector, times(1))
        .list(any(), any(), any(), any());
  }

  static Consumer<TableDbConnector> verifyCreate() {
    return connector -> verify(connector, times(1))
        .create(any(), any(), any(), any(), any());
  }

  static Consumer<TableDbConnector> verifyRetrieve() {
    return connector -> verify(connector, times(1))
        .retrieve(any(), any(), any());
  }

  static Consumer<TableDbConnector> verifyUpdate() {
    return connector -> verify(connector, times(1))
        .update(any(), any(), any(), any(), any());
  }

  static Consumer<TableDbConnector> verifyDelete() {
    return connector -> verify(connector, times(1))
        .delete(any(), any(), any());
  }

  static Consumer<TableDbConnector> verifyUpsert() {
    return connector -> verify(connector, times(1))
        .upsert(any(), any(), any(), any(), any());
  }

  static Stream<Arguments> operations() {
    return Stream.of(
        Arguments.of("list", list(), Action.List, verifyList()),
        Arguments.of("create", create(), Action.Create, verifyCreate()),
        Arguments.of("retrieve", retrieve(), Action.Retrieve, verifyRetrieve()),
        Arguments.of("update", update(), Action.Update, verifyUpdate()),
        Arguments.of("delete", delete(), Action.Delete, verifyDelete()),
        Arguments.of("upsert", upsert(), Action.Upsert, verifyUpsert())
    );
  }

  interface MyTestModel extends MutableEntity, Identifiable<String>, PropertyBasedObject<MyTestModel> {
  }

}

