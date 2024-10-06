package dev.apres.scaffolding.rule.simple;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.rule.Decision;
import dev.apres.scaffolding.rule.Facts;
import dev.apres.scaffolding.test.BaseTest;

class SimpleRuleTest extends BaseTest {

  @Test
  void testPredicate() {
    final var facts = mock(Facts.class);
    final var harness = spy(new TestRule());
    doReturn(true).when(harness).when(any());

    Truth.assertThat(harness.test(facts)).isTrue();
    verify(harness, times(1)).when(eq(facts));
  }

  @Test
  void testDefaultOrder() {
    final var harness = new TestRule();
    Truth.assertThat(harness.order()).isEqualTo(0);
  }

  @Test
  void testName() {
    final var harness = new TestRule();
    Truth.assertThat(harness.name()).isEqualTo("TestRule");
  }

  static class TestRule implements SimpleRule<Facts, Decision> {

    @Override
    public boolean when(@Nonnull final Facts facts) {
      return false;
    }

    @Nonnull
    @Override
    public List<Decision> then(@Nonnull final Facts facts) {
      return List.of();
    }

  }

}
