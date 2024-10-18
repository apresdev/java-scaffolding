package dev.apres.scaffolding.rule.algorithm;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.test.BaseTest;

class ChainOfResponsibilityCombiningAlgorithmTest extends BaseTest {

  private final List<Decision> input = List.of(mock(Decision.class), mock(Decision.class), mock(Decision.class), mock(Decision.class));
  private final List<Decision> output1 = List.of(mock(Decision.class), mock(Decision.class), mock(Decision.class));
  private final List<Decision> output2 = List.of(mock(Decision.class), mock(Decision.class));
  private final List<Decision> output3 = List.of(mock(Decision.class));

  @Mock
  DecisionCombiningAlgorithm<Decision> algorithm1;
  @Mock
  DecisionCombiningAlgorithm<Decision> algorithm2;
  @Mock
  DecisionCombiningAlgorithm<Decision> algorithm3;

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testConstructorNullDelegates() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ChainOfResponsibilityCombiningAlgorithm<>(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("delegates must not be null");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testCombinedNullDecisions() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new ChainOfResponsibilityCombiningAlgorithm<>(List.of()).combine(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("decisions must not be null");
  }

  @Test
  void testChainOfResponsibility() {

    // Mock the chain inputs and outputs.
    doReturn(output1).when(algorithm1).combine(eq(input));
    doReturn(output2).when(algorithm2).combine(eq(output1));
    doReturn(output3).when(algorithm3).combine(eq(output2));

    final var harness = new ChainOfResponsibilityCombiningAlgorithm<>(
        List.of(algorithm1, algorithm2, algorithm3)
    );

    final var output = harness.combine(input);

    Truth.assertThat(output).isSameInstanceAs(output3);

    verify(algorithm1, times(1)).combine(eq(input));
    verify(algorithm2, times(1)).combine(eq(output1));
    verify(algorithm3, times(1)).combine(eq(output2));
  }

}
