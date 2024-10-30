package dev.apres.scaffolding.rule.algorithm;

import static dev.apres.scaffolding.rule.access.AccessControlDecisions.allow;
import static dev.apres.scaffolding.rule.access.AccessControlDecisions.deny;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.test.BaseTest;

class SieveCombiningAlgorithmTest extends BaseTest {

  @Mock
  DecisionCombiningAlgorithm<Decision> algorithm;

  @SuppressWarnings({ "DataFlowIssue" })
  @Test
  void testConstructorNullSieveClass() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new SieveCombiningAlgorithm<>(null, algorithm)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("sieveClass must not be null");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testConstructorNullDelegate() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new SieveCombiningAlgorithm<>(Decision.class, null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("delegate must not be null");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testCombinedNullDecisions() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new SieveCombiningAlgorithm<>(Decision.class, algorithm).combine(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("decisions must not be null");
  }

  @Test
  void testCombine() {
    final var decision1 = mock(Decision.class);
    final var decision2 = deny(); // This should be the first decision chosen by the delegate
    final var decision3 = mock(Decision.class);
    final var decision4 = allow(); // This should be the second decision chosen by the delegate
    final var decision5 = mock(Decision.class);
    final var decision6 = allow(); // This should be filtered by the delegate
    final var decision7 = mock(Decision.class);

    final var input = List.of(decision1, decision2, decision3, decision4, decision5, decision6, decision7);
    final var expected = List.of(
        decision1, // Everything found before the first sieve instance.
        decision2, decision4, // The combined sieved results
        decision3, decision5, decision7 // Everything after the sieved results.
    );

    final var harness = new SieveCombiningAlgorithm<Decision, AccessControlDecision>(
        AccessControlDecision.class,
        decisions -> decisions.stream().limit(2).toList()
    );

    final var output = harness.combine(input);
    Truth.assertThat(output).isEqualTo(expected);

  }

}
