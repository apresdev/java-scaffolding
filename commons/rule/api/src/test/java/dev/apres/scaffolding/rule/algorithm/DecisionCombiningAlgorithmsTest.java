package dev.apres.scaffolding.rule.algorithm;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class DecisionCombiningAlgorithmsTest extends BaseTest implements TestUtilities {

  @Test
  void testUseFirst() {
    final var d1 = mock(Decision.class);
    final var d2 = mock(Decision.class);
    final var d3 = mock(Decision.class);

    final var input = List.of(d1, d2, d3);
    final var expected = List.of(d1);

    final var harness = DecisionCombiningAlgorithms.useFirst();
    final var output = harness.combine(input);

    Truth.assertThat(output).isEqualTo(expected);

  }

  @Test
  void testUseLast() {
    final var d1 = mock(Decision.class);
    final var d2 = mock(Decision.class);
    final var d3 = mock(Decision.class);

    final var input = List.of(d1, d2, d3);
    final var expected = List.of(d3);

    final var harness = DecisionCombiningAlgorithms.useLast();
    final var output = harness.combine(input);

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testPessimistic() {
    Truth.assertThat(DecisionCombiningAlgorithms.pessimistic())
        .isInstanceOf(PessimisticAccessCombiningAlgorithm.class);
  }

  @Test
  void testOptimistic() {
    Truth.assertThat(DecisionCombiningAlgorithms.optimistic())
        .isInstanceOf(OptimisticAccessCombiningAlgorithm.class);
  }

  @SuppressWarnings("rawtypes")
  @Test
  void testChain() {
    final var alg1 = mock(DecisionCombiningAlgorithm.class);
    final var alg2 = mock(DecisionCombiningAlgorithm.class);

    final var output = DecisionCombiningAlgorithms.chain(alg1, alg2);
    Truth.assertThat(output)
        .isInstanceOf(ChainOfResponsibilityCombiningAlgorithm.class);

    Truth.assertThat(((ChainOfResponsibilityCombiningAlgorithm) output).delegates)
        .isEqualTo(List.of(alg1, alg2));

  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Test
  void testChainIterable() {
    final var alg1 = mock(DecisionCombiningAlgorithm.class);
    final var alg2 = mock(DecisionCombiningAlgorithm.class);

    final var output = DecisionCombiningAlgorithms.chain(List.of(alg1, alg2));
    Truth.assertThat(output)
        .isInstanceOf(ChainOfResponsibilityCombiningAlgorithm.class);

    Truth.assertThat(((ChainOfResponsibilityCombiningAlgorithm) output).delegates)
        .isEqualTo(List.of(alg1, alg2));

  }

  @SuppressWarnings({ "rawtypes" })
  @Test
  void testSieve() {
    final var algorithm = DecisionCombiningAlgorithms.<AccessControlDecision>useFirst();

    final var output = DecisionCombiningAlgorithms.sieve(
        AccessControlDecision.class, algorithm);

    Truth.assertThat(output)
        .isInstanceOf(SieveCombiningAlgorithm.class);

    Truth.assertThat(((SieveCombiningAlgorithm) output).sieveClass)
        .isEqualTo(AccessControlDecision.class);

    Truth.assertThat(((SieveCombiningAlgorithm) output).delegate)
        .isEqualTo(algorithm);

  }

  @SuppressWarnings("DataFlowIssue")
  @ParameterizedTest(name = "{0}")
  @MethodSource("algorithms")
  <T extends Decision> void testNullDecisions(
      @Nonnull final String ignored,
      @Nonnull final DecisionCombiningAlgorithm<T> algorithm
  ) {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> algorithm.combine(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("decisions must not be null");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("canReturnEmpty")
  <T extends Decision> void testEmptyDecisions(
      @Nonnull final String ignored,
      @Nonnull final DecisionCombiningAlgorithm<T> algorithm
  ) {
    Truth.assertThat(algorithm.combine(List.of())).isEmpty();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("alwaysDecides")
  <T extends Decision> void testAlwaysDecides(
      @Nonnull final String ignored,
      @Nonnull final DecisionCombiningAlgorithm<T> algorithm
  ) {
    Truth.assertThat(algorithm.combine(List.of())).hasSize(1);
  }

  static Stream<Arguments> algorithms() {
    return Stream.of(
        Arguments.of("useFirst", DecisionCombiningAlgorithms.useFirst()),
        Arguments.of("useLast", DecisionCombiningAlgorithms.useLast()),
        Arguments.of("pessimistic", DecisionCombiningAlgorithms.pessimistic()),
        Arguments.of("optimistic", DecisionCombiningAlgorithms.optimistic()),
        Arguments.of("chain", DecisionCombiningAlgorithms.chain()),
        Arguments.of("sieve", DecisionCombiningAlgorithms.sieve(AccessControlDecision.class, DecisionCombiningAlgorithms.useFirst()))
    );
  }

  static Stream<Arguments> canReturnEmpty() {
    return Stream.of(
        Arguments.of("useFirst", DecisionCombiningAlgorithms.useFirst()),
        Arguments.of("useLast", DecisionCombiningAlgorithms.useLast()),
        Arguments.of("chain", DecisionCombiningAlgorithms.chain()),
        Arguments.of("sieve", DecisionCombiningAlgorithms.sieve(AccessControlDecision.class, DecisionCombiningAlgorithms.useFirst()))
    );
  }

  static Stream<Arguments> alwaysDecides() {
    return Stream.of(
        Arguments.of("pessimistic", DecisionCombiningAlgorithms.pessimistic()),
        Arguments.of("optimistic", DecisionCombiningAlgorithms.optimistic())
    );
  }

}
