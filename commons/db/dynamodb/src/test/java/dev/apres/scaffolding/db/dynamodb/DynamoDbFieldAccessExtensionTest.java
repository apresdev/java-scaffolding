package dev.apres.scaffolding.db.dynamodb;

import static dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision.allow;
import static dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision.deny;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.truth.Truth;
import dagger.Binds;
import dagger.Component;
import dagger.Module;
import dagger.multibindings.IntoSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbExtensionContext;
import software.amazon.awssdk.enhanced.dynamodb.internal.operations.OperationName;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.db.AccessForbiddenException;
import dev.apres.scaffolding.db.table.EntityIdentifier;
import dev.apres.scaffolding.db.table.TableDbModule;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.db.table.filters.rule.TableFacts;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision;
import dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessRule;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.property.PropertyBasedObject;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.simple.SimpleRuleEngineProvider;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbFieldAccessExtensionTest extends BaseTest {

  /** The rule engine with the business logic in it. */
  private RuleEngine<TableFacts, TableFieldAccessDecision> ruleEngine;

  private Map<String, AttributeValue> item;

  @BeforeEach
  void setUp() {
    final var myComponent = DaggerDynamoDbFieldAccessExtensionTest_MyComponent.create();

    this.ruleEngine = myComponent.ruleEngineProvider().provide(myComponent.knowledgeBase());

    final var pk = TableKey.parse("tenant:DynamoDbFieldAccessExtensionTest");
    final var sk = EntityIdentifier.of(MyEntity.class, "Test");

    this.item = Map.of(
        "pk", AttributeValue.fromS(pk.toString()),
        "sk", AttributeValue.fromS(sk.toString()),
        "nonSensitive", AttributeValue.fromS("should be non-sensitive"),
        "sensitive", AttributeValue.fromS("should be sensitive")
    );

    AuthContext.get().user("my-test-user");
    AuthContext.get().group("my-test-group");

  }

  /**
   * Create a test model with two properties, a nonSensitive property available to everyone, and a sensitive property that is not available to guest
   * users.
   */
  @Model
  interface MyEntity extends PropertyBasedObject<MyEntity> {

    @Nonnull
    String nonSensitive();

    @Nonnull
    String sensitive();

  }

  /**
   * Create a test module to inject the test rule.
   */
  @Module(includes = { TableDbModule.class })
  interface MyModule {

    /** Add the rule that explicitly denies guest users to access the sensitive property. */
    @Binds
    @IntoSet
    TableFieldAccessRule bindGuestCannotAccessSensitive(GuestCannotAccessSensitive r);

    /** Add the rule that allows all users to access the sensitive property. */
    @Binds
    @IntoSet
    TableFieldAccessRule bindAllowAllSensitive(AllowAllSensitive r);

  }

  /**
   * Create a test component to instantiate the rule engine.
   */
  @Singleton
  @Component(modules = { MyModule.class })
  interface MyComponent {

    SimpleRuleEngineProvider ruleEngineProvider();

    Set<TableFieldAccessRule> knowledgeBase();

  }

  /**
   * Create a test rule that denies the sensitive field when the user is a guest.  This should override the allow-all.
   */
  @Singleton
  static class GuestCannotAccessSensitive extends TableFieldAccessRule {

    @Inject
    GuestCannotAccessSensitive() {
      super();
    }

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return hasGroup(facts, "guest")
             && isEntity(facts, MyEntity.class);
    }

    @Override
    protected TableFieldAccessDecision decision(@Nonnull final TableFacts facts) {
      return deny("sensitive");
    }

  }

  /**
   * Create a test rule that allows all users to access the sensitive field.
   */
  @Singleton
  static class AllowAllSensitive extends TableFieldAccessRule {

    @Inject
    AllowAllSensitive() {
      super();
    }

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return true;
    }

    @Override
    protected TableFieldAccessDecision decision(@Nonnull final TableFacts facts) {
      return allow("sensitive");
    }

  }

  /** Group the beforeWrite scenarios together. */
  @Nested
  class BeforeWrite {

    @Test
    void testNonGuest() {

      final var harness = new DynamoDbFieldAccessExtension("test", ruleEngine);

      final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
      doReturn(item).when(input).items();
      doReturn(OperationName.PUT_ITEM).when(input).operationName();

      final var output = harness.beforeWrite(input);

      Truth.assertThat(output.updateExpression()).isNull();
      Truth.assertThat(output.transformedItem()).isEqualTo(item);

    }

    @Test
    void testGuest() {

      final var harness = new DynamoDbFieldAccessExtension("test", ruleEngine);

      final var input = mock(DynamoDbExtensionContext.BeforeWrite.class);
      doReturn(item).when(input).items();
      doReturn(OperationName.PUT_ITEM).when(input).operationName();

      AuthContext.get().group("guest");
      final var cause = assertThrows(
          AccessForbiddenException.class,
          () -> harness.beforeWrite(input)
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("user does not have permissions to modify the fields at the path [sensitive]");

    }

  }

  /** Group the afterRead scenarios together. */
  @Nested
  class AfterRead {

    @Test
    void testNonGuest() {

      final var harness = new DynamoDbFieldAccessExtension("test", ruleEngine);

      final var input = mock(DynamoDbExtensionContext.AfterRead.class);
      doReturn(item).when(input).items();

      final var output = harness.afterRead(input);

      Truth.assertThat(output.transformedItem()).containsKey("nonSensitive");
      Truth.assertThat(output.transformedItem()).containsKey("sensitive");

    }

    @Test
    void testGuest() {

      final var harness = new DynamoDbFieldAccessExtension("test", ruleEngine);

      final var input = mock(DynamoDbExtensionContext.AfterRead.class);
      doReturn(item).when(input).items();

      AuthContext.get().group("guest");
      final var output = harness.afterRead(input);

      Truth.assertThat(output.transformedItem()).containsKey("nonSensitive");
      Truth.assertThat(output.transformedItem()).doesNotContainKey("sensitive");

    }

  }

}
