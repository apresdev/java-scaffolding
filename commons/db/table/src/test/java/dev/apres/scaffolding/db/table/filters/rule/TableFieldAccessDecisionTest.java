package dev.apres.scaffolding.db.table.filters.rule;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rule.access.Effect;

class TableFieldAccessDecisionTest {

  @Test
  void testAllow() {
    final var decision = TableFieldAccessDecision.allow("foo");

    Truth.assertThat(decision.field()).isEqualTo("foo");
    Truth.assertThat(decision.effect()).isEqualTo(Effect.Allow);
  }

  @Test
  void testDeny() {
    final var decision = TableFieldAccessDecision.deny("bar");

    Truth.assertThat(decision.field()).isEqualTo("bar");
    Truth.assertThat(decision.effect()).isEqualTo(Effect.Deny);
  }

}
