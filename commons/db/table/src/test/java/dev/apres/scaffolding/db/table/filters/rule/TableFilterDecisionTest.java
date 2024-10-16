package dev.apres.scaffolding.db.table.filters.rule;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.db.table.filters.ConditionalExpression;
import dev.apres.scaffolding.test.BaseTest;

class TableFilterDecisionTest extends BaseTest {

  @Test
  void testOf() {
    final var conditional = mock(ConditionalExpression.class);
    final var decision = TableFilterDecision.of(conditional);

    Truth.assertThat(decision).isNotNull();
    Truth.assertThat(decision.conditionalExpression()).isEqualTo(conditional);

  }

}
