package dev.apres.scaffolding.rule.algorithm;

import static dev.apres.scaffolding.rule.algorithm.DecisionCombiningAlgorithms.pessimistic;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Function;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.Effect;
import dev.apres.scaffolding.test.BaseTest;

class GroupByCombiningAlgorithmTest extends BaseTest {

  @Mock
  private Function<String, DecisionCombiningAlgorithm<GroupableAccessControlDecision>> combiner;

  @SuppressWarnings({ "DataFlowIssue" })
  @Test
  void testConstructorNullSieveClass() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new GroupByCombiningAlgorithm<>(null, combiner)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("groupBy must not be null");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testConstructorNullCombiner() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new GroupByCombiningAlgorithm<>(GroupableAccessControlDecision::group, null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("combiner must not be null");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testCombinedNullDecisions() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new GroupByCombiningAlgorithm<>(GroupableAccessControlDecision::group, combiner).handle(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("decisions must not be null");
  }

  @Test
  void testCombine() {
    final var decision1 = GroupableAccessControlDecision.allow("one");
    final var decision2 = GroupableAccessControlDecision.deny("two");
    final var decision3 = GroupableAccessControlDecision.deny("one");
    final var decision4 = GroupableAccessControlDecision.allow("two");
    final var decision5 = GroupableAccessControlDecision.allow("three");
    final var decision6 = GroupableAccessControlDecision.deny("four");
    final var decision7 = GroupableAccessControlDecision.allow("three");
    final var decision8 = GroupableAccessControlDecision.allow("four");

    final var input = List.of(decision1, decision2, decision3, decision4, decision5, decision6, decision7, decision8);
    final var expected = List.of(
        decision3, // Group one should be denied, because decision3 denied
        decision2, // Group two should be denied, because decision2 denied
        decision5, // Group three should be allowed, because decision5 was the first allow of all allow
        decision6  // Group four should be denied, because decision6 denied
    );

    final var harness = new GroupByCombiningAlgorithm<>(
        GroupableAccessControlDecision::group,
        (group) -> pessimistic(
            () -> GroupableAccessControlDecision.deny(group),
            () -> GroupableAccessControlDecision.allow(group)
        )
    );

    final var output = harness.handle(input);
    Truth.assertThat(output).containsExactlyElementsIn(expected);

  }

  @Model
  interface GroupableAccessControlDecision extends AccessControlDecision {

    @Nonnull
    String group();

    static GroupableAccessControlDecision allow(@Nonnull final String group) {
      return _GroupableAccessControlDecision.builder()
          .group(group)
          .effect(Effect.Allow)
          .build();
    }

    static GroupableAccessControlDecision deny(@Nonnull final String group) {
      return _GroupableAccessControlDecision.builder()
          .group(group)
          .effect(Effect.Deny)
          .build();
    }

  }

}
