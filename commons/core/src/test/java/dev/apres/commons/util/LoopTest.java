package dev.apres.scaffolding.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;
import dev.apres.scaffolding.util.Loop.IterableOption;
import dev.apres.scaffolding.util.Loop.MapOption;

class LoopTest extends BaseTest implements TestUtilities {

  @Test
  void testMapIterableToImmutableList() throws Exception {
    Iterable<String> mapped = Loop.map(List.of("a", "b", "c"), s -> s + "_mapped");
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", "b_mapped", "c_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableList.class);
  }

  @Test
  void testMapArrayToImmutableList() throws Exception {
    Iterable<String> mapped = Loop.map(new String[] { "a", "b", "c" }, s -> s + "_mapped");
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", "b_mapped", "c_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableList.class);
  }

  @Test
  void testMapIterableToMutableList() throws Exception {
    Iterable<String> mapped = Loop.map(List.of("a", "b", "c"), s -> s + "_mapped", EnumFlags.of(IterableOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", "b_mapped", "c_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ArrayList.class);
  }

  @Test
  void testMapIterableToMutableListWithNullValues() throws Exception {
    Iterable<String> mapped = Loop.map(List.of("a", "b", "c"), s -> "b".equals(s) ? null : s + "_mapped", EnumFlags.of(IterableOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", null, "c_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ArrayList.class);
  }

  @Test
  void testMapIterableToUnmodifiableListWithNullValues() throws Exception {
    Collection<String> mapped = Loop.map(
        List.of("a", "b", "c"),
        s -> "b".equals(s) ? null : s + "_mapped",
        EnumFlags.of(IterableOption.ALLOW_NULL_VALUES)
    );
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", null, "c_mapped")
        .inOrder();
    Assertions.assertThrows(UnsupportedOperationException.class, () -> mapped.add("d"));
  }

  @Test
  void testMapIterableToSet() throws Exception {
    Iterable<String> mapped = Loop.map(List.of("a", "b", "a"), s -> s + "_mapped", EnumFlags.of(IterableOption.SET));
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", "b_mapped");
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableSet.class);
  }

  @Test
  void testMapIterableToMutableSet() throws Exception {
    Iterable<String> mapped = Loop.map(List.of("a", "b", "a"), s -> s + "_mapped", EnumFlags.of(IterableOption.SET, IterableOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", "b_mapped");
    Truth.assertThat(mapped)
        .isInstanceOf(HashSet.class);
  }

  @Test
  void testMapIterableToUnmodifiableSetWithNullValues() throws Exception {
    Collection<String> mapped = Loop.map(
        List.of("a", "b", "c"),
        s -> "b".equals(s) ? null : s + "_mapped",
        EnumFlags.of(IterableOption.SET, IterableOption.ALLOW_NULL_VALUES)
    );
    Truth.assertThat(mapped)
        .containsExactly("a_mapped", null, "c_mapped");
    Assertions.assertThrows(UnsupportedOperationException.class, () -> mapped.add("d"));
  }

  @Test
  void testFilterIterable() throws Exception {
    Iterable<String> filtered = Loop.filter(List.of("a", "b", "c"), s -> !"b".equals(s));
    Truth.assertThat(filtered)
        .containsExactly("a", "c").inOrder();
    Truth.assertThat(filtered)
        .isInstanceOf(ImmutableList.class);
  }

  @Test
  void testMapThenFilterIterable() throws Exception {
    Iterable<String> mappedAndFiltered = Loop.mapThenFilter(
        List.of("a", "b", "c"),
        s -> "b".equals(s) ? null : s + "_mapped",
        Objects::nonNull,
        EnumFlags.empty()
    );
    Truth.assertThat(mappedAndFiltered)
        .containsExactly("a_mapped", "c_mapped").inOrder();
    Truth.assertThat(mappedAndFiltered)
        .isInstanceOf(ImmutableList.class);
  }

  @Test
  void testFilterThenMapIterable() throws Exception {
    Iterable<String> mappedAndFiltered = Loop.filterThenMap(
        List.of("a", "b", "c"),
        s -> !"b".equals(s),
        s -> s + "_mapped",
        EnumFlags.empty()
    );
    Truth.assertThat(mappedAndFiltered)
        .containsExactly("a_mapped", "c_mapped").inOrder();
    Truth.assertThat(mappedAndFiltered)
        .isInstanceOf(ImmutableList.class);
  }

  @Test
  void testMapIterableToImmutableMap() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(List.of("a", "b", "c"), s -> s + "_key", s -> s + "_value");
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "b_key", "b_value", "c_key", "c_value");
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testMapIterableToMutableMap() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(List.of("a", "b", "c"), s -> s + "_key", s -> s + "_value", EnumFlags.of(MapOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "b_key", "b_value", "c_key", "c_value");
    Truth.assertThat(mapped)
        .isInstanceOf(HashMap.class);
  }

  @Test
  void testMapIterableToImmutableSortedMap() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(List.of("a", "c", "b"), s -> s + "_key", s -> s + "_value", EnumFlags.of(MapOption.SORTED));
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "b_key", "b_value", "c_key", "c_value")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testMapIterableToImmutableOrderPreservingMap() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(List.of("a", "c", "b"), s -> s + "_key", s -> s + "_value", EnumFlags.of(MapOption.PRESERVE_ORDER));
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "c_key", "c_value", "b_key", "b_value")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testMapIterableToMutableSortedMap() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(
        List.of("a", "c", "b"),
        s -> s + "_key",
        s -> s + "_value",
        EnumFlags.of(MapOption.SORTED, MapOption.MUTABLE)
    );
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "b_key", "b_value", "c_key", "c_value")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(TreeMap.class);
  }

  @Test
  void testMapIterableToMutableOrderPreservingMap() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(
        List.of("a", "c", "b"),
        s -> s + "_key",
        s -> s + "_value",
        EnumFlags.of(MapOption.PRESERVE_ORDER, MapOption.MUTABLE)
    );
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "c_key", "c_value", "b_key", "b_value")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(LinkedHashMap.class);
  }

  @Test
  void testMapIterableToUnodifiableMapWithNullValues() throws Exception {
    Map<String, String> mapped = Loop.mapToMap(
        List.of("a", "b", "c"),
        s -> s + "_key",
        s -> "b".equals(s) ? null : s + "_value",
        EnumFlags.of(MapOption.ALLOW_NULL_VALUES)
    );
    Truth.assertThat(mapped)
        .containsExactly("a_key", "a_value", "b_key", null, "c_key", "c_value");
    Assertions.assertThrows(UnsupportedOperationException.class, () -> mapped.put("d", "4"));
  }

  @Test
  void testMapMapToImmutableMap() throws Exception {
    Map<String, String> mapped = Loop.map(Map.of("a", 1, "b", 2, "c", 3), s -> s + "_mapped");
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "b", "2_mapped", "c", "3_mapped");
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testMapMapToMutableMap() throws Exception {
    Map<String, String> mapped = Loop.map(Map.of("a", 1, "b", 2, "c", 3), s -> s + "_mapped", EnumFlags.of(MapOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "b", "2_mapped", "c", "3_mapped");
    Truth.assertThat(mapped)
        .isInstanceOf(HashMap.class);
  }

  @Test
  void testMapMapToMutableMapWithNullValue() throws Exception {
    Map<String, String> mapped = Loop.map(Map.of("a", 1, "b", 2, "c", 3), s -> s == 2 ? null : s + "_mapped", EnumFlags.of(MapOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "b", null, "c", "3_mapped");
    Truth.assertThat(mapped)
        .isInstanceOf(HashMap.class);
  }

  @Test
  void testMapMapToUnmodifiableMapWithNullValue() throws Exception {
    Map<String, String> mapped = Loop.map(
        Map.of("a", 1, "b", 2, "c", 3),
        s -> s == 2 ? null : s + "_mapped",
        EnumFlags.of(MapOption.ALLOW_NULL_VALUES)
    );
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "b", null, "c", "3_mapped");
    Assertions.assertThrows(UnsupportedOperationException.class, () -> mapped.put("d", "4"));
  }

  @Test
  void testMapMapToMutableMapWithNullKey() throws Exception {
    Map<String, Object> map = new HashMap<>();
    map.put("a", 1);
    map.put(null, 2);
    map.put("c", 3);
    Map<String, String> mapped = Loop.map(map, s -> s + "_mapped", EnumFlags.of(MapOption.MUTABLE));
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", null, "2_mapped", "c", "3_mapped");
    Truth.assertThat(mapped)
        .isInstanceOf(HashMap.class);
  }

  @Test
  void testMapMapToImmutableSortedMap() throws Exception {
    Map<String, String> mapped = Loop.map(ImmutableMap.of("a", 1, "c", 3, "b", 2), s -> s + "_mapped", EnumFlags.of(MapOption.SORTED));
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "b", "2_mapped", "c", "3_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testMapMapToImmutableOrderPreservingMap() throws Exception {
    Map<String, String> mapped = Loop.map(ImmutableMap.of("a", 1, "c", 3, "b", 2), s -> s + "_mapped", EnumFlags.of(MapOption.PRESERVE_ORDER));
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "c", "3_mapped", "b", "2_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testMapMapToMutableSortedMap() throws Exception {
    Map<String, String> mapped = Loop.map(
        ImmutableMap.of("a", 1, "c", 3, "b", 2),
        s -> s + "_mapped",
        EnumFlags.of(MapOption.SORTED, MapOption.MUTABLE)
    );
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "b", "2_mapped", "c", "3_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(TreeMap.class);
  }

  @Test
  void testMapMapToMutableOrderPreservingMap() throws Exception {
    Map<String, String> mapped = Loop.map(
        ImmutableMap.of("a", 1, "c", 3, "b", 2),
        s -> s + "_mapped",
        EnumFlags.of(MapOption.PRESERVE_ORDER, MapOption.MUTABLE)
    );
    Truth.assertThat(mapped)
        .containsExactly("a", "1_mapped", "c", "3_mapped", "b", "2_mapped")
        .inOrder();
    Truth.assertThat(mapped)
        .isInstanceOf(LinkedHashMap.class);
  }

  @Test
  void testMapMapKeyAndValueToImmutableMap() throws Exception {
    Map<String, String> mapped = Loop.map(Map.of("a", 1, "b", 2, "c", 3), s -> s + "_key", s -> s + "_value", EnumFlags.empty());
    Truth.assertThat(mapped)
        .containsExactly("a_key", "1_value", "b_key", "2_value", "c_key", "3_value");
    Truth.assertThat(mapped)
        .isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testFilterMapByValue() throws Exception {
    Map<String, Integer> filtered = Loop.filterByValue(
        Map.of("a", 1, "b", 2, "c", 3),
        v -> v > 1
    );
    Truth.assertThat(filtered).containsExactly("b", 2, "c", 3);
    Truth.assertThat(filtered).isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testFilterMapByValueToMutableMap() throws Exception {
    Map<String, Integer> filtered = Loop.filterByValue(
        Map.of("a", 1, "b", 2, "c", 3),
        v -> v > 1,
        EnumFlags.of(MapOption.MUTABLE)
    );
    Truth.assertThat(filtered).containsExactly("b", 2, "c", 3);
    Truth.assertThat(filtered).isInstanceOf(HashMap.class);
  }

  @Test
  void testFilterMapByKey() throws Exception {
    Map<String, Integer> filtered = Loop.filterByKey(
        Map.of("a", 1, "b", 2, "c", 3),
        k -> !"b".equals(k)
    );
    Truth.assertThat(filtered).containsExactly("a", 1, "c", 3);
    Truth.assertThat(filtered).isInstanceOf(ImmutableMap.class);
  }

  @Test
  void testFilterMapByKeyToMutableMap() throws Exception {
    Map<String, Integer> filtered = Loop.filterByKey(
        Map.of("a", 1, "b", 2, "c", 3),
        k -> !"b".equals(k),
        EnumFlags.of(MapOption.MUTABLE)
    );
    Truth.assertThat(filtered).containsExactly("a", 1, "c", 3);
    Truth.assertThat(filtered).isInstanceOf(HashMap.class);
  }

}
