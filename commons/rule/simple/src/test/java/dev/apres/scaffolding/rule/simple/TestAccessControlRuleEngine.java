package dev.apres.scaffolding.rule.simple;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.rule.access.AccessControlDecisions;
import dev.apres.scaffolding.rule.algorithm.DecisionCombiningAlgorithm;

/**
 * A test harness for Access Control Simple Rules.
 *
 * @param <F> The type of facts the rule evaluates.
 */
public interface TestAccessControlRuleEngine<F extends Facts, D extends AccessControlDecision> extends TestAccessControl<F> {

  RuleEngine<F, D> ruleEngine();

  DecisionCombiningAlgorithm<D> decisionCombiningAlgorithm();

  @TestFactory
  default Stream<DynamicTest> testAllowed() throws NoSuchMethodException {
    final var ruleEngine = ruleEngine();
    final var combiner = decisionCombiningAlgorithm();
    return whenAllowed()
        .map(
            testCase -> dynamicTest(
                testCase.name(),
                () -> {
                  final var decisions = ruleEngine.execute(testCase.facts());
                  final var combined = combiner.combine(decisions);

                  Truth.assertThat(combined).contains(AccessControlDecisions.allow());
                  Truth.assertThat(combined).doesNotContain(AccessControlDecisions.deny());
                }
            )
        );
  }

  @TestFactory
  default Stream<DynamicTest> testDenied() throws NoSuchMethodException {
    final var ruleEngine = ruleEngine();
    final var combiner = decisionCombiningAlgorithm();
    return whenDenied()
        .map(
            testCase -> dynamicTest(
                testCase.name(),
                () -> {
                  final var decisions = ruleEngine.execute(testCase.facts());
                  final var combined = combiner.combine(decisions);

                  Truth.assertThat(combined).doesNotContain(AccessControlDecisions.allow());
                  Truth.assertThat(combined).contains(AccessControlDecisions.deny());
                }
            )
        );
  }

}
