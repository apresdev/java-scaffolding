package io.lavyzon.commons.model.test;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.model.annotation.TestGeneratedModelObject;
import io.lavyzon.commons.serde.Deserializer.StringSerializedInput;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.test.BaseTest;

class MyModelWithAnyTest extends BaseTest implements TestGeneratedModelObject<MyModelWithAny>, BaseMyModelTest {

  @Override
  public InstanceWrapper<MyModelWithAny> instances() {
    return new InstanceWrapper<>(
        () -> _MyModelWithAny
            .builder()
            .str("str1")
            .putAny("k1", "v1")
            .putAny("k2", "v2")
            .build(),
        _MyModelWithAny.builder().str("str2").putAny("k1", "v1").build()
    );
  }

  @Test
  void testGetAnyByName() throws Exception {
    MyModelWithAny model = instances().instance1();
    Truth.assertThat((String) model.get("k1")).isEqualTo("v1");
    Truth.assertThat((String) model.get("k2")).isEqualTo("v2");
    Map<String, Object> map = model.get("any");
    Truth.assertThat(map).isEqualTo(model.any());
    var missing = model.get("missing");
    Truth.assertThat(missing).isNull();
  }

  @Test
  void testSetAnyByName() throws Exception {
    MyModelWithAny model = instances().instance1();
    Truth.assertThat(model.with("k1", "new"))
        .isEqualTo(_MyModelWithAny
                       .builder()
                       .str("str1")
                       .putAny("k1", "new")
                       .putAny("k2", "v2")
                       .build());
    Truth.assertThat(model.with("k3", "new"))
        .isEqualTo(_MyModelWithAny
                       .builder()
                       .from(model)
                       .putAny("k3", "new")
                       .build());
    Truth.assertThat(model.with("any.k3", "new"))
        .isEqualTo(_MyModelWithAny
                       .builder()
                       .from(model)
                       .putAny("k3", "new")
                       .build());
  }

  @Test
  void testSerialize() throws Exception {
    Serde serde = serde();
    MyModelWithAny model = instances().instance1();
    String yaml = serde.serialize(model).asString();
    Truth.assertThat(yaml)
        .isEqualTo("""
                   ---
                   str: "str1"
                   k1: "v1"
                   k2: "v2"
                   """);
    var deserialized = serde.deserialize(new StringSerializedInput(yaml), MyModelWithAny.class);
    Truth.assertThat(deserialized).isEqualTo(model);
  }

}
