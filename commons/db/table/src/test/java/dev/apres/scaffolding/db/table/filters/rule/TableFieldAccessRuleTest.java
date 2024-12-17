package dev.apres.scaffolding.db.table.filters.rule;

import static dev.apres.scaffolding.db.table.filters.rule.TableFieldAccessDecision.deny;

import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

import dev.apres.scaffolding.context.AuthContext;
import dev.apres.scaffolding.db.table.EntityName;
import dev.apres.scaffolding.db.table.TableKey;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.test.BaseTest;

class TableFieldAccessRuleTest extends BaseTest {

  final TableFieldAccessRuleTest.MyFieldAccessRule rule = new TableFieldAccessRuleTest.MyFieldAccessRule();
  @Mock
  private TableFacts facts;

  @Test
  void testThen() {
    final var decision = rule.then(facts);

    Truth.assertThat(decision).hasSize(1);
    Truth.assertThat(decision.get(0).field()).isEqualTo("bar");
    Truth.assertThat(decision.get(0).effect()).isEqualTo(Effect.Deny);
  }

  @BeforeEach
  void setupTest() {
    AuthContext.get().clear();
  }

  @ParameterizedTest
  @MethodSource("matches")
  void testWhenMatches(@Nonnull final String group, @Nonnull final EntityName entityName) {
    AuthContext.get().group(group);
    final var facts = TableFacts.from("db", TableKey.parse("Tenant:testWhenMatches"), entityName);
    Truth.assertThat(rule.when(facts)).isTrue();
  }

  @ParameterizedTest
  @MethodSource("notMatches")
  void testWhenNotMatches(@Nullable final String group, @Nonnull final EntityName entityName) {
    if (null != group) {
      AuthContext.get().group(group);
    }
    final var facts = TableFacts.from("db", TableKey.parse("Tenant:testWhenMatches"), entityName);
    Truth.assertThat(rule.when(facts)).isFalse();
  }

  static Stream<Arguments> matches() {
    return Stream.of(
        Arguments.of("targetGroup", EntityName.fromClass(TableFilterRuleTest.class)),
        Arguments.of("targetGroup", EntityName.of("Foo")),
        Arguments.of("targetGroup", EntityName.of("Bar"))
    );
  }

  static Stream<Arguments> notMatches() {
    return Stream.of(
        Arguments.of("targetGroup", EntityName.of("Baz")),
        Arguments.of(null, EntityName.fromClass(TableFilterRuleTest.class)),
        Arguments.of(null, EntityName.of("Foo")),
        Arguments.of(null, EntityName.of("Baz"))
    );
  }

  class MyFieldAccessRule extends TableFieldAccessRule {

    @Override
    public boolean when(@Nonnull final TableFacts facts) {

      if (!hasGroup(facts, "targetGroup")) {
        return false;
      }

      return isEntity(facts, TableFilterRuleTest.class)
             || isEntity(facts, "Foo")
             || isEntity(facts, EntityName.of("Bar"));
    }

    @Override
    protected TableFieldAccessDecision decision(@Nonnull TableFacts facts) {
      return deny("bar");
    }

  }

}
