package dev.apres.scaffolding.type;

import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;
import dev.apres.scaffolding.type.StructType.Attribute;
import dev.apres.scaffolding.type.StructType.Struct;

class StructTypeTest extends BaseTest implements TestModelObject<StructType> {

  @Override
  public InstanceWrapper<StructType> instances() {
    return new InstanceWrapper<>(
        () -> new StructType(new Attribute("str", SimpleType.STRING), new Attribute("int", NumberType.INT)),
        new StructType(new Attribute("bool", SimpleType.BOOLEAN))
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name()).isEqualTo("Struct<str: STRING, int: INT>");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(instances().instance1().javaType()).isEqualTo(Struct.class);
  }

  @Test
  void testCastMap() throws Exception {
    StructType type = instances().instance1();
    Struct struct = type.cast(Map.of("str", "a", "int", 1, "other", "value"));
    Truth.assertThat(struct).isEqualTo(new Struct(type, List.of("a", 1)));
  }

  @Test
  void testCastMapWithNullValues() throws Exception {
    StructType type = instances().instance1();
    Struct struct = type.cast(Map.of("str", "a", "other", "value"));
    Truth.assertThat(struct).isEqualTo(new Struct(type, List.of("a", Null.INSTANCE)));
  }

  @Test
  void testCastObject() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> instances().instance1().cast(new Object()));
  }

  @Test
  void testAsMap() throws Exception {
    Truth.assertThat(new Struct(instances().instance1(), List.of("a", 1)).asMap()).containsExactly("str", "a", "int", 1);
  }

  @Test
  void testAsMapWithNullValues() throws Exception {
    List<Object> values = Lists.newArrayList();
    values.add(null);
    values.add(1);
    Truth.assertThat(new Struct(instances().instance1(), values).asMap()).containsExactly("str", null, "int", 1);
  }

  @Test
  void testInvalidStruct() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new Struct(instances().instance1(), List.of("a")));
  }

}
