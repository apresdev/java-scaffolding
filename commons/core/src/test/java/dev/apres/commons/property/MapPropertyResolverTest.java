package dev.apres.scaffolding.property;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.property.MapPropertyResolver.FlatOptions;
import dev.apres.scaffolding.test.BaseTest;

class MapPropertyResolverTest extends BaseTest {

  private Map<String, Object> flat;
  private Map<String, Object> flatWithLists;
  private Map<String, Object> nested;
  private Map<String, Object> nestedAsMap;
  private Map<String, Object> nestedWithLists;
  private Map<String, Object> nestedWithoutLists;

  @BeforeEach
  void beforeEach() throws Exception {
    flat = ImmutableMap.<String, Object>builder()
        .put("top", "value")
        .put("a.b", 2)
        .put("a.c", 3)
        .put("a.d.e", 5)
        .put("a.d.f", 6)
        .put("x.y.z", 26)
        .put("obj1.str", "str1")
        .put("obj2.str", "str2")
        .put("obj2.nested.str", "nested")
        .put("obj2.map.k1.str", "v1")
        .put("obj2.map.k2.str", "v2")
        .put("obj2.list.0.str", "e1")
        .put("obj2.list.1.str", "e2")
        .build();
    flatWithLists = ImmutableMap.<String, Object>builder()
        .put("top", "value")
        .put("a.b", 2)
        .put("a.c", 3)
        .put("a.d.e", 5)
        .put("a.d.f", 6)
        .put("x.y.z", 26)
        .put("obj1.str", "str1")
        .put("obj1.list", List.of())
        .put("obj2.str", "str2")
        .put("obj2.nested.str", "nested")
        .put("obj2.nested.list", List.of())
        .put("obj2.map.k1.str", "v1")
        .put("obj2.map.k1.list", List.of())
        .put("obj2.map.k2.str", "v2")
        .put("obj2.map.k2.list", List.of())
        .put("obj2.list", List.of(new MyPropertyObject("e1"), new MyPropertyObject("e2")))
        .build();
    nested = Map.of(
        "top", "value",
        "a", Map.of(
            "b", 2,
            "c", 3,
            "d", Map.of(
                "e", 5,
                "f", 6
            )
        ),
        "x", Map.of(
            "y", Map.of("z", 26)
        ),
        "obj1", new MyPropertyObject("str1"),
        "obj2", new MyPropertyObject(
            "str2",
            new MyPropertyObject("nested"),
            Map.of("k1", new MyPropertyObject("v1"), "k2", new MyPropertyObject("v2")),
            List.of(new MyPropertyObject("e1"), new MyPropertyObject("e2"))
        )
    );
    nestedAsMap = Map.of(
        "top", "value",
        "a", Map.of(
            "b", 2,
            "c", 3,
            "d", Map.of(
                "e", 5,
                "f", 6
            )
        ),
        "x", Map.of(
            "y", Map.of("z", 26)
        ),
        "obj1", Map.of("str", "str1", "list", List.of()),
        "obj2", Map.of(
            "str", "str2",
            "nested", Map.of("str", "nested", "list", List.of()),
            "map", Map.of(
                "k1", Map.of("str", "v1", "list", List.of()),
                "k2", Map.of("str", "v2", "list", List.of())
            ),
            "list", List.of(new MyPropertyObject("e1"), new MyPropertyObject("e2"))
        )
    );
    nestedWithLists = Map.of(
        "top", "value",
        "a", Map.of(
            "b", 2,
            "c", 3,
            "d", Map.of(
                "e", 5,
                "f", 6
            )
        ),
        "x", Map.of(
            "y", Map.of("z", 26)
        ),
        "obj1", Map.of("str", "str1"),
        "obj2", Map.of(
            "str", "str2",
            "nested", Map.of("str", "nested"),
            "map", Map.of(
                "k1", Map.of("str", "v1"),
                "k2", Map.of("str", "v2")
            ),
            "list", List.of(
                Map.of("str", "e1"),
                Map.of("str", "e2")
            )
        )
    );
    nestedWithoutLists = Map.of(
        "top", "value",
        "a", Map.of(
            "b", 2,
            "c", 3,
            "d", Map.of(
                "e", 5,
                "f", 6
            )
        ),
        "x", Map.of(
            "y", Map.of("z", 26)
        ),
        "obj1", Map.of("str", "str1"),
        "obj2", Map.of(
            "str", "str2",
            "nested", Map.of("str", "nested"),
            "map", Map.of(
                "k1", Map.of("str", "v1"),
                "k2", Map.of("str", "v2")
            ),
            "list", Map.of(
                "0", Map.of("str", "e1"),
                "1", Map.of("str", "e2")
            )
        )
    );
  }

  @Test
  void testFlatten() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.flatten(nested);
    Truth.assertThat(map).containsExactlyEntriesIn(flat);
    assertImmutable(map);
  }

  @Test
  void testFlattenWithLists() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.flatten(nested, new FlatOptions(false));
    Truth.assertThat(map).containsExactlyEntriesIn(flatWithLists);
    assertImmutable(map);
  }

  @Test
  void testFlattenCustomSeparator() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.flatten(
        Map.of("x", Map.of("y", Map.of("z", "value"))),
        new FlatOptions('/', true)
    );
    Truth.assertThat(map)
        .containsExactly("x/y/z", "value");
    assertImmutable(map);
  }

  @Test
  void testUnFlatten() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(flat);
    Truth.assertThat(map).containsExactlyEntriesIn(nestedWithLists);
    assertImmutable(map);
  }

  @Test
  void testUnFlattenCustomSeparator() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(
        Map.of("x/y/z", "value"),
        new FlatOptions('/', true)
    );
    Truth.assertThat(map)
        .containsExactly("x", Map.of("y", Map.of("z", "value")));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenWithLists() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(flatWithLists);
    Truth.assertThat(map).containsExactlyEntriesIn(nestedAsMap);
    assertImmutable(map);
  }

  @Test
  void testUnFlattenWithoutLists() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(flat, new FlatOptions(false));
    Truth.assertThat(map).containsExactlyEntriesIn(nestedWithoutLists);
    assertImmutable(map);
  }

  @Test
  void testUnFlattenBadMapTopKeyFirst() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("a", 1, "a.b", 2)));
  }

  @Test
  void testUnFlattenBadMapNestedKeyFirst() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("a.b", 2, "a", 1));
    Truth.assertThat(map).containsExactly("a", 1);
    assertImmutable(map);
  }

  @Test
  void testUnFlattenListOfObjects() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k.0.a", 1, "k.0.b", 2, "k.1.a", 3));
    Truth.assertThat(map).containsExactly("k", List.of(Map.of("a", 1, "b", 2), Map.of("a", 3)));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenListOfObjectsOutOfOrder() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k.1.a", 3, "k.0.a", 1, "k.0.b", 2));
    Truth.assertThat(map).containsExactly("k", List.of(Map.of("a", 1, "b", 2), Map.of("a", 3)));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenListOfObjectsWithMissingElements() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k.0.a", 1, "k.0.b", 2, "k.2.a", 3));
    Truth.assertThat(map).containsExactly("k", List.of(Map.of("a", 1, "b", 2), Null.INSTANCE, Map.of("a", 3)));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenListOfPrimitives() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k.0", 1, "k.1", 2, "k.2", 3));
    Truth.assertThat(map).containsExactly("k", List.of(1, 2, 3));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenListOfListsOfPrimitives() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k.0.0", 1, "k.0.1", 2, "k.1.0", 3));
    Truth.assertThat(map).containsExactly("k", List.of(List.of(1, 2), List.of(3)));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenMixedList() throws Exception {
    Map<String, Object> map = MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k", List.of("a"), "k.1", "b", "k.2", "c"));
    Truth.assertThat(map).containsExactly("k", List.of("a", "b", "c"));
    assertImmutable(map);
  }

  @Test
  void testUnFlattenBadList() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k", "not a list", "k.1", "b"))
    );
  }

  @Test
  void testUnFlattenBadListElement() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> MapPropertyResolver.INSTANCE.unFlatten(ImmutableMap.of("k.0", "not a list", "k.0.a", 1))
    );
  }

  private void assertImmutable(Object object) {
    assertImmutable(null, object);
  }

  private void assertImmutable(Property property, Object object) {
    if (object instanceof Map<?, ?> map) {
      assertImmutable(property, map);
    } else if (object instanceof Iterable<?> iterable) {
      assertImmutable(property, iterable);
    }
  }

  private void assertImmutable(Property property, Map<?, ?> map) {
    Truth.assertWithMessage(property + " expected to be immutable").that(map).isInstanceOf(ImmutableMap.class);
    for (Entry<?, ?> entry : map.entrySet()) {
      assertImmutable(property(property, (String) entry.getKey()), entry.getValue());
    }
  }

  private void assertImmutable(Property property, Iterable<?> iterable) {
    Truth.assertWithMessage(property + " expected to be immutable").that(iterable).isInstanceOf(ImmutableList.class);
    for (int i = 0; i < Iterables.size(iterable); i++) {
      assertImmutable(property(property, String.valueOf(i)), Iterables.get(iterable, i));
    }
  }

  private Property property(Property parent, String name) {
    return parent == null ? new Property(name) : parent.nest(name);
  }

}
