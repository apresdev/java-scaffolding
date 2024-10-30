package dev.apres.scaffolding.rule.simple;

import java.util.stream.Collectors;

import com.google.common.collect.Sets;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;

/**
 * TestFullCoverage attempts to ensure that a TestTableAccessRule tests every possible permutation of subject, resource, and action.
 */
public interface TestRuleCoverage<F extends Facts, D extends Decision> extends TestSimpleRule<F, D>, TestPermutations<F> {

  @Test
  default void testCoverage() {

    final var input = Sets.<F>newHashSet();
    final var expected = allPermutations();

    input.addAll(whenFires().map(OnFires::facts).collect(Collectors.toSet()));
    input.addAll(whenDoesNotFires().map(OnNotFires::facts).collect(Collectors.toSet()));

    Truth.assertWithMessage("rules should test every possible permutation")
        .that(input)
        .isEqualTo(expected);
  }

}
