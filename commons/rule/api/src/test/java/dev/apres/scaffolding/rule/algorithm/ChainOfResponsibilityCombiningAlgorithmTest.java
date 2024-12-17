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
  private DecisionCombiningAlgorithm<Decision> algorithm1;
  @Mock
  private DecisionCombiningAlgorithm<Decision> algorithm2;
  @Mock
  private DecisionCombiningAlgorithm<Decision> algorithm3;

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testCombinedNullDecisions() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> DecisionCombiningAlgorithms.chain().handle(null)
    );

    Truth.assertThat(cause).hasMessageThat().endsWith("must not be null");
  }

  @Test
  void testChainOfResponsibility() {

    // Mock the chain inputs and outputs.
    doReturn(output1).when(algorithm1).handle(eq(input));
    doReturn(output2).when(algorithm2).handle(eq(output1));
    doReturn(output3).when(algorithm3).handle(eq(output2));

    final var harness = DecisionCombiningAlgorithms.chain(algorithm1, algorithm2, algorithm3);

    final var output = harness.handle(input);

    Truth.assertThat(output).isSameInstanceAs(output3);

    verify(algorithm1, times(1)).handle(eq(input));
    verify(algorithm2, times(1)).handle(eq(output1));
    verify(algorithm3, times(1)).handle(eq(output2));
  }

}
