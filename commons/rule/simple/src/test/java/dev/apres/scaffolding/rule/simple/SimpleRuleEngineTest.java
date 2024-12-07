package dev.apres.scaffolding.rule.simple;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.sort.Sortable;
import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("unchecked")
class SimpleRuleEngineTest extends BaseTest {

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testNullKnowledgeBase() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new SimpleRuleEngine<>(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("knowledgeBase must not be null");
  }

  @Test
  void testEmptyKnowledgeBase() {
    assertDoesNotThrow(
        () -> new SimpleRuleEngine<>(Set.of()).execute(mock(Facts.class))
    );
  }

  @Test
  void testSimple() {

    // First rule specified, should occur last
    final var decision1 = mock(Decision.class);
    final var rule1 = mockDoesFire(decision1);
    doReturn(0).when(rule1).order();

    // Second rule specified, should occur before rule 1
    final var decision21 = mock(Decision.class);
    final var decision22 = mock(Decision.class);
    final var rule2 = mockDoesNotFire(decision21, decision22);
    doReturn(Sortable.before(rule1.order())).when(rule1).order();

    // Third rule specified, should occur before rule 2
    final var decision31 = mock(Decision.class);
    final var decision32 = mock(Decision.class);
    final var decision33 = mock(Decision.class);
    final var rule3 = mockDoesFire(decision31, decision32, decision33);
    doReturn(Sortable.before(rule2.order())).when(rule1).order();

    // Create a rule engine, giving the rules in an order not comparable to their sort order.
    final var harness = new SimpleRuleEngine<>(List.of(rule1, rule2, rule3));

    final var decisions = harness.execute(
        mock(Facts.class)
    );

    Truth.assertThat(decisions).hasSize(4);
    Truth.assertThat(decisions).containsExactly(
        decision31, decision32, decision33, decision1
    );
  }

  private static SimpleRule<Facts, Decision> mockDoesFire(@Nonnull final Decision... decisions) {
    final var rule = mock(SimpleRule.class);
    doCallRealMethod().when(rule).test(any());
    doReturn(true).when(rule).when(any());
    doReturn(List.of(decisions)).when(rule).then(any());
    return rule;
  }

  private static SimpleRule<Facts, Decision> mockDoesNotFire(@Nonnull final Decision... decisions) {
    final var rule = mock(SimpleRule.class);
    doCallRealMethod().when(rule).test(any());
    doReturn(false).when(rule).when(any());
    doReturn(List.of(decisions)).when(rule).then(any());
    return rule;
  }

}
