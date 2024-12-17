package dev.apres.scaffolding.rule.algorithm;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Function;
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
import dev.apres.scaffolding.rule.access.AccessControlDecisions;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.Reflections;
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
    final var output = harness.handle(input);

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
    final var output = harness.handle(input);

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testPessimistic() {
    Truth.assertThat(DecisionCombiningAlgorithms.pessimistic(AccessControlDecisions::deny, AccessControlDecisions::allow))
        .isInstanceOf(PessimisticAccessCombiningAlgorithm.class);
  }

  @Test
  void testOptimistic() {
    Truth.assertThat(DecisionCombiningAlgorithms.optimistic(AccessControlDecisions::deny, AccessControlDecisions::allow))
        .isInstanceOf(OptimisticAccessCombiningAlgorithm.class);
  }

  @SuppressWarnings({ "unchecked" })
  @Test
  void testChain() {
    final var alg1 = mock(DecisionCombiningAlgorithm.class);
    final var alg2 = mock(DecisionCombiningAlgorithm.class);

    final var input = mock(List.class);
    final var list1 = mock(List.class);
    final var list2 = mock(List.class);

    doReturn(list1).when(alg1).handle(eq(input));
    doReturn(list2).when(alg2).handle(eq(list1));

    final var harness = DecisionCombiningAlgorithms.chain(alg1, alg2);
    final var output = harness.handle(input);

    Truth.assertThat(output).isSameInstanceAs(list2);
    verify(alg1, times(1)).handle(eq(input));
    verify(alg2, times(1)).handle(eq(list1));

  }

  @SuppressWarnings({ "unchecked" })
  @Test
  void testChainIterable() {
    final var alg1 = mock(DecisionCombiningAlgorithm.class);
    final var alg2 = mock(DecisionCombiningAlgorithm.class);

    final var input = mock(List.class);
    final var list1 = mock(List.class);
    final var list2 = mock(List.class);

    doReturn(list1).when(alg1).handle(eq(input));
    doReturn(list2).when(alg2).handle(eq(list1));

    final var harness = DecisionCombiningAlgorithms.chain(List.of(alg1, alg2));
    final var output = harness.handle(input);

    Truth.assertThat(output).isSameInstanceAs(list2);
    verify(alg1, times(1)).handle(eq(input));
    verify(alg2, times(1)).handle(eq(list1));

  }

  @SuppressWarnings({ "rawtypes" })
  @Test
  void testSieve() throws Exception {
    final var algorithm = DecisionCombiningAlgorithms.<AccessControlDecision>useFirst();

    final var output = DecisionCombiningAlgorithms.sieve(
        AccessControlDecision.class, algorithm);

    Truth.assertThat(output)
        .isInstanceOf(SieveCombiningAlgorithm.class);

    Truth.assertThat(((SieveCombiningAlgorithm) output).sieveClass)
        .isEqualTo(AccessControlDecision.class);

    final var delegate = Reflections.getField(output, "delegate");

    Truth.assertThat(delegate)
        .isEqualTo(algorithm);

  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Test
  void testGroupBy() throws Exception {

    final Function<AccessControlDecision, Effect> groupBy = mock(Function.class);
    final Function<Effect, DecisionCombiningAlgorithm<AccessControlDecision>> combiner = mock(Function.class);

    final var output = DecisionCombiningAlgorithms.groupBy(groupBy, combiner);

    Truth.assertThat(output).isInstanceOf(GroupByCombiningAlgorithm.class);

    final var outputGroupBy = Reflections.getField(output, "groupBy");
    Truth.assertThat(outputGroupBy).isSameInstanceAs(groupBy);

    final var outputCombiner = Reflections.getField(output, "combiner");
    Truth.assertThat(outputCombiner).isSameInstanceAs(combiner);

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
        () -> algorithm.handle(null)
    );

    Truth.assertThat(cause).hasMessageThat().endsWith("must not be null");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("canReturnEmpty")
  <T extends Decision> void testEmptyDecisions(
      @Nonnull final String ignored,
      @Nonnull final DecisionCombiningAlgorithm<T> algorithm
  ) {
    Truth.assertThat(algorithm.handle(List.of())).isEmpty();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("alwaysDecides")
  <T extends Decision> void testAlwaysDecides(
      @Nonnull final String ignored,
      @Nonnull final DecisionCombiningAlgorithm<T> algorithm
  ) {
    Truth.assertThat(algorithm.handle(List.of())).hasSize(1);
  }

  static Stream<Arguments> algorithms() {
    return Stream.of(
        Arguments.of("useFirst", DecisionCombiningAlgorithms.useFirst()),
        Arguments.of("useLast", DecisionCombiningAlgorithms.useLast()),
        Arguments.of("pessimistic", DecisionCombiningAlgorithms.pessimistic(AccessControlDecisions::deny, AccessControlDecisions::allow)),
        Arguments.of("optimistic", DecisionCombiningAlgorithms.optimistic(AccessControlDecisions::deny, AccessControlDecisions::allow)),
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
        Arguments.of("pessimistic", DecisionCombiningAlgorithms.pessimistic(AccessControlDecisions::deny, AccessControlDecisions::allow)),
        Arguments.of("optimistic", DecisionCombiningAlgorithms.optimistic(AccessControlDecisions::deny, AccessControlDecisions::allow))
    );
  }

}
