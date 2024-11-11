package dev.apres.scaffolding.db.table;

import static dev.apres.scaffolding.rule.access.AccessControlDecisions.allow;
import static dev.apres.scaffolding.rule.access.AccessControlDecisions.deny;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts.Action;
import dev.apres.scaffolding.entity.Identifiable;
import dev.apres.scaffolding.entity.MutableEntity;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.test.BaseTest;

class AccessControlledTableConnectorTest extends BaseTest implements TestDelegateTableDbConnector {

  static final String DB_UNDER_TEST = "MyDb";
  static final TableKey collection = TableKey.parse("Test:AccessControlledTableConnectorTest");
  static final EntityName entityName = EntityName.fromClass(MyTestModel.class);

  @Mock
  RuleEngine<TableFacts, AccessControlDecision> ruleEngine;

  @Override
  public DelegatedTableConnector delegateTo(@Nonnull final TableDbConnector connector) {
    return new AccessControlledTableConnector(DB_UNDER_TEST, connector, ruleEngine);
  }

  @BeforeEach
  void setUp() {
    doReturn(List.of(allow())).when(ruleEngine).execute(any());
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

  static Stream<Arguments> operations() {
    return Stream.of(
        Arguments.of("list", list(), Action.List),
        Arguments.of("create", create(), Action.Create),
        Arguments.of("retrieve", retrieve(), Action.Retrieve),
        Arguments.of("update", update(), Action.Update),
        Arguments.of("delete", delete(), Action.Delete),
        Arguments.of("upsert", upsert(), Action.Upsert)
    );
  }

  interface MyTestModel extends MutableEntity, Identifiable<String>, PropertyBasedObject<MyTestModel> {
  }

}

