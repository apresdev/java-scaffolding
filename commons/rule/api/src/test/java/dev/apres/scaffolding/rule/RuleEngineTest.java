package dev.apres.scaffolding.rule;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class RuleEngineTest extends BaseTest {

  @Test
  void testEmpty() {
    final var harness = RuleEngine.empty();

    Truth.assertThat(harness).isNotNull();

    final var decisions = harness.execute(mock(Facts.class));
    Truth.assertThat(decisions).isEmpty();
  }

}
