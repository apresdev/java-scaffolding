package dev.apres.scaffolding.merge;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class AppendMergeStrategyTest extends BaseTest {

  private MergeStrategy strategy;

  @BeforeEach
  void beforeEach() throws Exception {
    strategy = MergeStrategy.append();
  }

  @Test
  void testMergePrimitives() throws Exception {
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
  void testMergeListBaseOnly() throws Exception {
    Truth.assertThat(strategy.merge(List.of("e1", "e2"), "v2")).isEqualTo("v2");
  }

  @Test
  void testMergeListOverrideOnly() throws Exception {
    Truth.assertThat(strategy.merge("v1", List.of("e1", "e2"))).isEqualTo(List.of("e1", "e2"));
  }

  @Test
  void testMergeOverrideWithNull() throws Exception {
    Truth.assertThat(strategy.merge("v1", null)).isEqualTo("v1");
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
  void testMergeMapsUseOverride() throws Exception {
    Truth.assertThat((Map<?, ?>) strategy.merge(
        Map.of("k1", "v1", "k2", "v2"),
        Map.of("__merge", "override", "k2", "override", "k3", "v3")
    )).containsExactly("k2", "override", "k3", "v3");
  }

  @Test
  void testMergeMapsRemoveKeys() throws Exception {
    Truth.assertThat((Map<?, ?>) strategy.merge(
        Map.of("k1", "v1", "k2", "v2", "k3", "v3", "k4", "v4"),
        Map.of("__remove", List.of("k1", "k2"), "k4", "override", "k5", "v5")
    )).containsExactly("k3", "v3", "k4", "override", "k5", "v5");
  }

  @Test
  void testMergeMapsRemoveKeysAsCommaSeparatedString() throws Exception {
    Truth.assertThat((Map<?, ?>) strategy.merge(
        Map.of("k1", "v1", "k2", "v2", "k3", "v3", "k4", "v4"),
        Map.of("__remove", "k1, k2", "k4", "override", "k5", "v5")
    )).containsExactly("k3", "v3", "k4", "override", "k5", "v5");
  }

  @Test
  void testMergeLists() throws Exception {
    Truth.assertThat((Iterable<?>) strategy.merge(
        List.of("e1", "e2"),
        List.of("e3")
    )).containsExactly("e1", "e2", "e3");
  }

  @Test
  void testMergeListsUseOverride() throws Exception {
    Truth.assertThat((Iterable<?>) strategy.merge(
        List.of("e1", "e2"),
        List.of(Map.of("__merge", "override"), "e3")
    )).containsExactly("e3");
  }

  @Test
  void testMergeListsRemoveElements() throws Exception {
    Truth.assertThat((Iterable<?>) strategy.merge(
        List.of("e1", "e2", "e3"),
        List.of(Map.of("__remove", List.of("e1", "e2")), "e4")
    )).containsExactly("e3", "e4");
  }

  @Test
  void testMergeListsRemoveElementsAsCommaSeparatedString() throws Exception {
    Truth.assertThat((Iterable<?>) strategy.merge(
        List.of("e1", "e2", "e3"),
        List.of(Map.of("__remove", "e1, e2"), "e4")
    )).containsExactly("e3", "e4");
  }

  @Test
  void testMergeListsById() throws Exception {
    Truth.assertThat((Iterable<?>) strategy.merge(
        List.of(
            Map.of("id", "e1", "k", "v1"),
            Map.of("id", "e2", "k", "v2")
        ),
        List.of(
            Map.of("__id", "id"),
            Map.of("id", "e2", "k", "override"),
            Map.of("id", "e3", "k", "v3")
        )
    )).containsExactly(
        Map.of("id", "e1", "k", "v1"),
        Map.of("id", "e2", "k", "override"),
        Map.of("id", "e3", "k", "v3")
    );
  }

  @Test
  void testMergeListsByIdAndRemoveElement() throws Exception {
    Truth.assertThat((Iterable<?>) strategy.merge(
        List.of(
            Map.of("id", "e1", "k", "v1"),
            Map.of("id", "e2", "k", "v2")
        ),
        List.of(
            Map.of("__id", "id", "__remove", "e1"),
            Map.of("id", "e2", "k", "override"),
            Map.of("id", "e3", "k", "v3")
        )
    )).containsExactly(
        Map.of("id", "e2", "k", "override"),
        Map.of("id", "e3", "k", "v3")
    );
  }

}
