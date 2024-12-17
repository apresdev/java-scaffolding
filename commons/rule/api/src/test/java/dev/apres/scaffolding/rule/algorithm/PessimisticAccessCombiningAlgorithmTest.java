package dev.apres.scaffolding.rule.algorithm;

import static dev.apres.scaffolding.rule.access.AccessControlDecisions.allow;
import static dev.apres.scaffolding.rule.access.AccessControlDecisions.deny;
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
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.AccessControlDecisions;
import dev.apres.scaffolding.test.BaseTest;

class PessimisticAccessCombiningAlgorithmTest extends BaseTest {

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testCombinedNullDecisions() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new PessimisticAccessCombiningAlgorithm<>(AccessControlDecisions::deny, AccessControlDecisions::allow).handle(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("decisions must not be null");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("combine")
  void testCombine(
      @Nonnull final String ignored,
      @Nonnull final List<AccessControlDecision> input,
      @Nonnull final AccessControlDecision expected
  ) {

    final var harness = new PessimisticAccessCombiningAlgorithm<>(AccessControlDecisions::deny, AccessControlDecisions::allow);
    final var output = harness.handle(input);

    Truth.assertThat(output).isEqualTo(List.of(expected));
  }

  @Nonnull
  static Stream<Arguments> combine() {
    return Stream.of(
        Arguments.of(
            "deny when empty",
            List.<AccessControlDecision>of(),
            deny()
        ),
        Arguments.of(
            "deny when contains deny and allow",
            List.of(deny(), allow(), deny(), allow()),
            deny()
        ),
        Arguments.of(
            "allow when contains a single allow",
            List.of(allow()),
            allow()
        ),
        Arguments.of(
            "allow when contains only allows",
            List.of(allow(), allow()),
            allow()
        ),
        Arguments.of(
            "deny when contains a single deny",
            List.of(deny(), deny()),
            deny()
        ),
        Arguments.of(
            "deny when contains only denies",
            List.of(deny(), deny()),
            deny()
        )
    );
  }

}
