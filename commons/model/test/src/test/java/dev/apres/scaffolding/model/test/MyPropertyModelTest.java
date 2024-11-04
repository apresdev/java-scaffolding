package dev.apres.scaffolding.model.test;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class MyPropertyModelTest extends BaseTest implements TestGeneratedModelObject<MyPropertyModel>, BaseMyModelTest {

  @Override
  public InstanceWrapper<MyPropertyModel> instances() {
    return new InstanceWrapper<>(
        () -> _MyPropertyModel.builder()
            .str("str1")
            .num(1)
            .child(_MyPropertyModel.builder()
                       .str("nest")
                       .num(11)
                       .build())
            .addValue("e1")
            .addValue("e2")
            .putMap("k1", "v1")
            .putMap("k2", "v2")
            .build(),
        _MyPropertyModel.builder()
            .str("str2")
            .num(2)
            .build()
    );
  }

  @SuppressWarnings("unchecked")
  @Test
  void testGetPropertyByName() throws Exception {
    MyPropertyModel model = instances().instance1();
    Truth.assertThat((String) model.get("str")).isEqualTo("str1");
    Truth.assertThat((int) model.get("num")).isEqualTo(1);
    Truth.assertThat((int) model.get("int")).isEqualTo(1);

    var child = model.get("child");
    Truth.assertThat(child).isEqualTo(model.child());
    Truth.assertThat((String) model.get("child.str")).isEqualTo("nest");
    Truth.assertThat((int) model.get("child.num")).isEqualTo(11);
    Truth.assertThat((int) model.get("child.int")).isEqualTo(11);

    Truth.assertThat((List<String>) model.get("value")).containsExactly("e1", "e2");
    Truth.assertThat((List<String>) model.get("values")).containsExactly("e1", "e2");
    Truth.assertThat((String) model.get("values.0")).isEqualTo("e1");
    Truth.assertThat((String) model.get("values.1")).isEqualTo("e2");

    Truth.assertThat((Map<String, String>) model.get("map")).containsExactly("k1", "v1", "k2", "v2");
    Truth.assertThat((String) model.get("map.k1")).isEqualTo("v1");
    Truth.assertThat((String) model.get("map.k2")).isEqualTo("v2");
  }

  @Test
  void testSetPropertyByName() throws Exception {
    MyPropertyModel model = instances().instance1();
    Truth.assertThat(model.with("str", "new"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .str("new")
                       .build());

    Truth.assertThat(model.with("num", 2))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .num(2)
                       .build());
    Truth.assertThat(model.with("int", 2))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .num(2)
                       .build());

    MyPropertyModel child = instances().otherInstance();
    Truth.assertThat(model.with("child", child))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .child(child)
                       .build());
    Truth.assertThat(model.with("child.str", "new"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .child(_MyPropertyModel
                                  .builder()
                                  .from(model.child())
                                  .str("new")
                                  .build())
                       .build());
    Truth.assertThat(model.with("child.num", 2))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .child(_MyPropertyModel
                                  .builder()
                                  .from(model.child())
                                  .num(2)
                                  .build())
                       .build());

    Truth.assertThat(model.with("values", List.of("a", "b")))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .values(List.of("a", "b"))
                       .build());
    Truth.assertThat(model.with("values.0", "a"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .values(List.of("a", "e2"))
                       .build());
    Truth.assertThat(model.with("values.1", "b"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .values(List.of("e1", "b"))
                       .build());
    Truth.assertThat(model.with("values.2", "c"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .values(List.of("e1", "e2", "c"))
                       .build());

    Truth.assertThat(model.with("map", Map.of("k", "v")))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .map(Map.of("k", "v"))
                       .build());
    Truth.assertThat(model.with("map.k1", "new"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .map(Map.of("k1", "new", "k2", "v2"))
                       .build());
  }

  @Test
  void testWithPropertyCastValue() throws Exception {
    MyPropertyModel model = instances().instance1();
    Truth.assertThat(model.with("int", "2"))
        .isEqualTo(_MyPropertyModel
                       .builder()
                       .from(model)
                       .num(2)
                       .build());
  }

  @Test
  void testPropertyNames() throws Exception {
    Truth.assertThat(instances().instance1().propertyNames()).containsExactly("str", "num", "child", "values", "map");
  }

  @Test
  void testPropertyNamesAndAliases() throws Exception {
    Truth.assertThat(instances().instance1().propertyNamesAndAliases())
        .containsExactly("str", "string", "num", "int", "child", "values", "value", "map");
  }

  @Test
  void testEntries() throws Exception {
    MyPropertyModel instance = instances().instance1();
    Truth.assertThat(instance.entries())
        .containsExactly(
            new SimpleImmutableEntry<>("str", instance.str()),
            new SimpleImmutableEntry<>("num", instance.num()),
            new SimpleImmutableEntry<>("child", instance.child()),
            new SimpleImmutableEntry<>("values", instance.values()),
            new SimpleImmutableEntry<>("map", instance.map())
        );
  }

  @Test
  void testSerialization() throws Exception {
    String yaml = serde().serialize(instances().instance1()).asString();
    Truth.assertThat(yaml)
        .isEqualTo(
            """
            ---
            str: "str1"
            num: 1
            child:
              str: "nest"
              num: 11
            values:
            - "e1"
            - "e2"
            map:
              k1: "v1"
              k2: "v2"
            """
        );

  }

}
