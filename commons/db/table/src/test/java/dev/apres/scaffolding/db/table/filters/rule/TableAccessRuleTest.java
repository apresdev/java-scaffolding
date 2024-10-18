package dev.apres.scaffolding.db.table.filters.rule;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rule.access.AccessControlDecision;
import dev.apres.scaffolding.test.BaseTest;

class TableAccessRuleTest extends BaseTest {

  @Test
  void testCondition() {
    final var input = mock(AccessControlDecision.class);
    final var harness = new MyTableAccessRule(input);

    Truth.assertWithMessage("TableAccessRule should always return exactly one decision")
        .that(harness.then(mock(TableFacts.class)))
        .containsExactly(input);
  }

  static class MyTableAccessRule extends TableAccessRule {

    @Nonnull
    private final AccessControlDecision decision;

    MyTableAccessRule(@Nonnull final AccessControlDecision decision) {
      super();
      this.decision = decision;
    }

    @Override
    public boolean when(@Nonnull final TableFacts facts) {
      return true;
    }

    @Override
    protected AccessControlDecision decision(@Nonnull final TableFacts facts) {
      return this.decision;
    }

  }

}
