package dev.apres.scaffolding.rule.simple;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import javax.inject.Singleton;

import com.google.common.truth.Truth;
import dagger.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.test.BaseTest;

class SimpleRuleEngineProviderTest extends BaseTest {

  private SimpleRuleEngineProvider harness;

  @BeforeEach
  void setupTest() {
    final var component = DaggerSimpleRuleEngineProviderTest_TestComponent.create();

    harness = component.ruleEngineProvider();

  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testNullKnowledgeBase() {
    final var clause = assertThrows(
        InvalidArgumentException.class,
        () -> harness.provide(null)
    );

    Truth.assertThat(clause).hasMessageThat().isEqualTo("knowledgeBase must not be null");
  }

  @SuppressWarnings("unchecked")
  @Test
  void testProvide() {

    final SimpleRule<Facts, Decision> rule1 = mock(SimpleRule.class);
    doReturn(0).when(rule1).order();

    final SimpleRule<Facts, Decision> rule2 = mock(SimpleRule.class);
    doReturn(Sortable.after(rule1.order())).when(rule1).order();

    final SimpleRule<Facts, Decision> rule3 = mock(SimpleRule.class);
    doReturn(Sortable.before(rule1.order())).when(rule1).order();

    final var knowledgeBase = Set.of(rule1, rule2, rule3);

    final var output = harness.provide(knowledgeBase);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isInstanceOf(SimpleRuleEngine.class);

    final var simpleRuleEngine = (SimpleRuleEngine<Facts, Decision, SimpleRule<Facts, Decision>>) output;

    Truth.assertThat(simpleRuleEngine.knowledgeBase).containsExactly(
        rule3, rule1, rule2
    );
  }

  @Singleton
  @Component(modules = { SimpleRuleModule.class })
  interface TestComponent {

    SimpleRuleEngineProvider ruleEngineProvider();

  }

}
