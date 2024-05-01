package dev.apres.scaffolding.property;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableMap;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.context.Context;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("unchecked")
class PropertyResolverTest extends BaseTest {

  private MyPropertyObject model1;
  private MyPropertyObject model2;
  private MyPropertyObject model3;
  private MyPropertyObject newModel;

  @BeforeEach
  void beforeEach() throws Exception {
    newModel = new MyPropertyObject("new");
    model3 = new MyPropertyObject("p3");
    model2 = new MyPropertyObject(
        "p2",
        model3,
        ImmutableMap.of(
            "k2_1", new MyPropertyObject("v2.1"),
            "k2_2", new MyPropertyObject("v2.2")
        ),
        List.of(
            new MyPropertyObject("e2.1", new MyPropertyObject("en2.1"), Map.of(), List.of()),
            new MyPropertyObject("e2.2")
        )
    );
    model1 = new MyPropertyObject(
        "p1",
        model2,
        ImmutableMap.of(
            "k1_1", new MyPropertyObject("v1.1", new MyPropertyObject("kn1.1"), Map.of(), List.of()),
            "k1_2", new MyPropertyObject("v1.2", new MyPropertyObject("kn1.2"), Map.of(), List.of())
        ),
        List.of(
            new MyPropertyObject(
                "e1.1",
                new MyPropertyObject(
                    "en1.1",
                    null,
                    Map.of(),
                    List.of(new MyPropertyObject("enn1.1.1"), new MyPropertyObject("enn1.1.2"))
                ),
                Map.of(),
                List.of(new MyPropertyObject("en1.1.1"), new MyPropertyObject("en1.1.2"))
            ),
            new MyPropertyObject(
                "e1.2",
                new MyPropertyObject("en1.2", null, Map.of(), List.of(new MyPropertyObject("enn1.2.1"))),
                Map.of(),
                List.of()
            )
        )
    );
  }

  @Test
  void testPropertyNamesAndAliases() throws Exception {
    Truth.assertThat(model1.propertyNamesAndAliases()).containsExactly("str", "nested", "map", "list");
  }

  @Test
  void testWritablePropertyNames() throws Exception {
    Truth.assertThat(model1.writablePropertyNames()).containsExactly("str", "nested", "map", "list");
  }

  @Test
  void testGetTopLevel() throws Exception {
    Truth.assertThat((String) model1.get("str")).isEqualTo(model1.str());
    Truth.assertThat((MyPropertyObject) model1.get("nested")).isEqualTo(model1.nested());
    Truth.assertThat((Map<String, MyPropertyObject>) model1.get("map")).isEqualTo(model1.map());
    Truth.assertThat((List<MyPropertyObject>) model1.get("list")).isEqualTo(model1.list());
  }

  @Test
  void testGeNested() throws Exception {
    Truth.assertThat((String) model1.get("nested.str")).isEqualTo(model2.str());
    Truth.assertThat((String) model1.get("nested.nested.str")).isEqualTo(model3.str());
  }

  @Test
  void testGeNull() throws Exception {
    Truth.assertThat((String) model1.get("nested.nested.nested.str")).isNull();
  }

  @Test
  void testGetUnknown() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> model1.get("unknown"));
  }

  @Test
  void testGetInvalidProperty() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> model1.get("str.value"));
  }

  @Test
  void testGetKeyInNestedMap() throws Exception {
    Truth.assertThat((String) model1.get("map.k1_1.str")).isEqualTo("v1.1");
    Truth.assertThat((String) model1.get("map.k1_1.nested.str")).isEqualTo("kn1.1");
    Truth.assertThat((String) model1.get("nested.map.k2_1.str")).isEqualTo("v2.1");
  }

  @Test
  void testGetMissingKeyInNestedMap() throws Exception {
    var missing = model1.get("map.missing");
    Truth.assertThat(missing).isNull();
  }

  @Test
  void testGetMissingNestedKeyInNestedMap() throws Exception {
    var missing = model1.get("map.missing.nested");
    Truth.assertThat(missing).isNull();
  }

  @Test
  void testGetNestedKeyInList() throws Exception {
    Truth.assertThat((List<String>) model1.get("list.str")).containsExactly("e1.1", "e1.2");
    Truth.assertThat((List<String>) model1.get("nested.list.str")).containsExactly("e2.1", "e2.2");
  }

  @Test
  void testGetNestedKeyInEmptyList() throws Exception {
    Truth.assertThat((List<String>) model3.get("list.str")).isEmpty();
  }

  @Test
  void testGetNestedKeyInListElement() throws Exception {
    Truth.assertThat((List<String>) model1.get("list.nested.str")).containsExactly("en1.1", "en1.2");
  }

  @Test
  void testGetNestedKeyInListElementWithMissingValue() throws Exception {
    Truth.assertThat((List<String>) model2.get("list.nested.str")).containsExactly("en2.1", Null.INSTANCE);
  }

  @Test
  void testGetNestedLists() throws Exception {
    Truth.assertThat((List<List<String>>) model1.get("list.nested.list.str"))
        .containsExactly(List.of("enn1.1.1", "enn1.1.2"), List.of("enn1.2.1"));
  }

  @Test
  void testGetListElement() throws Exception {
    var element0 = model1.get("list.0");
    Truth.assertThat(element0).isEqualTo(model1.list().get(0));
    var element1 = model1.get("list.1");
    Truth.assertThat(element1).isEqualTo(model1.list().get(1));
  }

  @Test
  void testGetPropertyInListElement() throws Exception {
    Truth.assertThat((String) model1.get("list.0.str")).isEqualTo("e1.1");
    Truth.assertThat((String) model1.get("list.1.str")).isEqualTo("e1.2");
  }

  @Test
  void testGetMissingListElement() throws Exception {
    var missing = model1.get("list.2");
    Truth.assertThat(missing).isNull();
  }

  @Test
  void testGetPropertyMissingListElement() throws Exception {
    var missing = model1.get("list.2.str");
    Truth.assertThat(missing).isNull();
  }

  @Test
  void testGetListElementInvalidIndex() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> model1.get("list.-1"));
  }

  @Test
  void testGetContext() throws Exception {
    Context.get().getOrCreate("nested").set("key", "value");
    String value = PropertyResolver.INSTANCE.get(Context.get(), new Property("nested.key"));
    Truth.assertThat(value).isEqualTo("value");
  }

  @Test
  void testWithTopLevel() throws Exception {
    Truth.assertThat(model1.with("str", "new1")).isEqualTo(new MyPropertyObject("new1", model2, model1.map(), model1.list()));
    Truth.assertThat(model1.with("nested", model3)).isEqualTo(new MyPropertyObject(model1.str(), model3, model1.map(), model1.list()));
  }

  @Test
  void testWithUnchangedTopLevel() throws Exception {
    Truth.assertThat(model1.with("str", "p1")).isSameInstanceAs(model1);
    Truth.assertThat(model1.with("nested", model2)).isSameInstanceAs(model1);
  }

  @Test
  void testWithNested() throws Exception {
    Truth.assertThat(model1.with("nested.str", "new2"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            new MyPropertyObject("new2", model3, model2.map(), model2.list()),
            model1.map(),
            model1.list()
        ));
    Truth.assertThat(model1.with("nested.nested.str", "new3"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            new MyPropertyObject(model2.str(), new MyPropertyObject("new3"), model2.map(), model2.list()),
            model1.map(),
            model1.list()
        ));
  }

  @Test
  void testWithNestedUnchanged() throws Exception {
    Truth.assertThat(model1.with("nested.str", "p2")).isSameInstanceAs(model1);
  }

  @Test
  void testWithNull() throws Exception {
    Truth.assertThat(model1.with("nested.nested", null))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            new MyPropertyObject(model2.str(), null, model2.map(), model2.list()),
            model1.map(),
            model1.list()
        ));
  }

  @Test
  void testWithUnknown() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> model1.with("unknown", "value"));
  }

  @Test
  void testWithInvalidProperty() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> model1.with("str.value", "value"));
  }

  @Test
  void testWithKeyInNestedMap() throws Exception {
    Truth.assertThat(model1.with("map.k1_1.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            ImmutableMap.of(
                "k1_1", new MyPropertyObject("new", new MyPropertyObject("kn1.1"), Map.of(), List.of()),
                "k1_2", model1.get("map.k1_2")
            ),
            model1.list()
        ));

    Truth.assertThat(model1.with("map.k1_1.nested.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            ImmutableMap.of(
                "k1_1", new MyPropertyObject("v1.1", newModel, Map.of(), List.of()),
                "k1_2", model1.get("map.k1_2")
            ),
            model1.list()
        ));

    Truth.assertThat(model1.with("nested.map.k2_1.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            new MyPropertyObject(model2.str(), model3, ImmutableMap.of(
                "k2_1", newModel,
                "k2_2", model2.get("map.k2_2")
            ), model2.list()),
            model1.map(),
            model1.list()
        ));
  }

  @Test
  void testWithNewKeyInMap() throws Exception {
    Truth.assertThat(model1.with("map.k1_3", newModel))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            ImmutableMap.of(
                "k1_1", model1.get("map.k1_1"),
                "k1_2", model1.get("map.k1_2"),
                "k1_3", newModel
            ),
            model1.list()
        ));

    Truth.assertThat(model1.with("nested.map.k2_3", newModel))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            new MyPropertyObject(
                model2.str(),
                model3,
                ImmutableMap.of(
                    "k2_1", model2.get("map.k2_1"),
                    "k2_2", model2.get("map.k2_2"),
                    "k2_3", newModel
                ),
                model2.list()
            ),
            model1.map(),
            model1.list()
        ));

    Truth.assertThat(model1.with("nested.nested.map.k3_1", newModel))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            new MyPropertyObject(
                model2.str(),
                new MyPropertyObject(model3.str(), null, Map.of("k3_1", newModel), List.of()),
                model2.map(),
                model2.list()
            ),
            model1.map(),
            model1.list()
        ));
  }

  @Test
  void testWithNestedKeyInList() throws Exception {
    Truth.assertThat(model2.with("list.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model2.str(),
            model3,
            model2.map(),
            List.of(
                new MyPropertyObject("new", new MyPropertyObject("en2.1"), Map.of(), List.of()),
                new MyPropertyObject("new")
            )
        ));
  }

  @Test
  void testWithMissingNestedKeyInList() throws Exception {
    Truth.assertThat(model2.with("list.nested.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model2.str(),
            model3,
            model2.map(),
            List.of(
                new MyPropertyObject("e2.1", new MyPropertyObject("new"), Map.of(), List.of()),
                new MyPropertyObject("e2.2", new MyPropertyObject("new"), Map.of(), List.of())
            )
        ));
  }

  @Test
  void testWithNestedNullValue() throws Exception {
    Truth.assertThat(model3.with("nested.str", "new"))
        .isEqualTo(new MyPropertyObject(model3.str(), new MyPropertyObject("new"), Map.of(), List.of()));
  }

  @Test
  void testWithNestedNullValueInLists() throws Exception {
    Truth.assertThat(model1.with("list.nested.list.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            model1.map(),
            List.of(
                new MyPropertyObject(
                    "e1.1",
                    new MyPropertyObject(
                        "en1.1",
                        null,
                        Map.of(),
                        List.of(new MyPropertyObject("new"), new MyPropertyObject("new"))
                    ),
                    Map.of(),
                    List.of(new MyPropertyObject("en1.1.1"), new MyPropertyObject("en1.1.2"))
                ),
                new MyPropertyObject(
                    "e1.2",
                    new MyPropertyObject("en1.2", null, Map.of(), List.of(new MyPropertyObject("new"))),
                    Map.of(),
                    List.of()
                )
            )
        ));
  }

  @Test
  void testWithListElement() throws Exception {
    Truth.assertThat(model1.with("list.0", newModel))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            model1.map(),
            List.of(
                newModel,
                model1.list().get(1)
            )
        ));
  }

  @Test
  void testWithNestedPropertyInListElement() throws Exception {
    MyPropertyObject element = model1.list().get(0);
    Truth.assertThat(model1.with("list.0.str", "new"))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            model1.map(),
            List.of(
                new MyPropertyObject(
                    "new",
                    element.nested(),
                    element.map(),
                    element.list()
                ),
                model1.list().get(1)
            )
        ));
  }

  @Test
  void testWithNewElementInList() throws Exception {
    Truth.assertThat(model1.with("list.2", newModel))
        .isEqualTo(new MyPropertyObject(
            model1.str(),
            model2,
            model1.map(),
            List.of(
                model1.list().get(0),
                model1.list().get(1),
                newModel
            )
        ));
  }

  @Test
  void testWithNewElementInListAtWrongPosition() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> model1.with("list.3", newModel));
  }

  @Test
  void testWithNestedPropertyInNewElementInList() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> model1.with("list.3.str", "new"));
  }

  @Test
  void testWithMissingNestedKey() throws Exception {
    record OtherPropertyObject(String str, OtherPropertyObject nested) implements PropertyBasedObject<OtherPropertyObject> {

      @Nullable
      @Override
      public <V> V getTopLevel(@Nonnull String name) {
        return (V) switch (name) {
          case "str" -> str();
          case "nested" -> nested();
          default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
        };
      }

      @Nonnull
      @Override
      public OtherPropertyObject withTopLevel(@Nonnull String name, @Nullable Object value) {
        return switch (name) {
          case "str" -> new OtherPropertyObject((String) value, nested());
          case "nested" -> new OtherPropertyObject(str(), (OtherPropertyObject) value);
          default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
        };
      }

      @Override
      public Set<String> propertyNames() {
        return Set.of("str", "nested");
      }

    }

    OtherPropertyObject obj = new OtherPropertyObject("v", null);
    Assertions.assertThrows(UnsupportedBranchException.class, () -> obj.with("nested.str", "new"));
  }

  @Test
  void testWithNewKeyInNestedMap() throws Exception {
    record MapRecord(String str, Map<String, Object> map) implements PropertyBasedObject<MapRecord> {

      @Nullable
      @Override
      public <V> V getTopLevel(@Nonnull String name) {
        return (V) switch (name) {
          case "str" -> str();
          case "map" -> map();
          default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
        };
      }

      @Nonnull
      @Override
      public <V> MapRecord withTopLevel(@Nonnull String name, @Nullable V value) {
        return switch (name) {
          case "str" -> new MapRecord((String) value, map());
          case "map" -> new MapRecord(str(), (Map<String, Object>) value);
          default -> throw PropertyResolver.INSTANCE.unknown(name, getClass());
        };
      }

      @Override
      public Set<String> propertyNames() {
        return Set.of("str", "map");
      }

      @Override
      @SuppressWarnings("unchecked")
      public <V> V create(String name) {
        if ("map".equals(name)) {
          return (V) Map.of();
        }
        return PropertyBasedObject.super.create(name);
      }

    }

    MapRecord obj = new MapRecord("v", null);
    Truth.assertThat(obj.with("map.nested.key", "value")).isEqualTo(new MapRecord("v", Map.of("nested", Map.of("key", "value"))));
  }

}
