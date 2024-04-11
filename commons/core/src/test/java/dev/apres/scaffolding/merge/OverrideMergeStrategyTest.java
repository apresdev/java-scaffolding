package dev.apres.scaffolding.merge;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class OverrideMergeStrategyTest extends BaseTest {

  private MergeStrategy strategy;

  @BeforeEach
  void beforeEach() throws Exception {
    strategy = MergeStrategy.override();
  }

  @Test
  void testMergeNonMap() throws Exception {
    Truth.assertThat(strategy.merge("v1", "v2")).isEqualTo("v2");
  }

  @Test
  void testMergeMapBaseOnly() throws Exception {
    Truth.assertThat(strategy.merge(Map.of("k", "v"), "v2")).isEqualTo("v2");
  }

  @Test
  void testMergeMapOverrideOnly() throws Exception {
    Truth.assertThat(strategy.merge("v1", Map.of("k", "v"))).isEqualTo(Map.of("k", "v"));
  }

  @Test
  void testMergeMaps() throws Exception {
    Truth.assertThat((Map<?, ?>) strategy.merge(
        Map.of("k1", "v1", "k2", "v2"),
        Map.of("k2", "override", "k3", "v3")
    )).containsExactly("k1", "v1", "k2", "override", "k3", "v3");
  }

  @Test
  void testMergeNestedMaps() throws Exception {
    Truth.assertThat((Map<?, ?>) strategy.merge(
        Map.of(
            "k1", Map.of("n1", "v1.1", "n2", "v1.2"),
            "k2", Map.of("n1", "v2.1", "n2", "v2.2")
        ),
        Map.of(
            "k2", Map.of("n1", "override"),
            "k3", Map.of("n1", "v3.1")
        )
    )).containsExactly(
        "k1", Map.of("n1", "v1.1", "n2", "v1.2"),
        "k2", Map.of("n1", "override", "n2", "v2.2"),
        "k3", Map.of("n1", "v3.1")
    );
  }

  @Test
  void testOverrideWithNull() throws Exception {
    Truth.assertThat(strategy.merge("v1", null)).isNull();
  }

}
